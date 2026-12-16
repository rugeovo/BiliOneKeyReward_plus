package github.rugeovo.bilionekeyreward.auth

import github.rugeovo.bilionekeyreward.config.LoginLimits
import java.util.ArrayDeque
import java.util.UUID

/** 由服务器主线程串行调用。时间取自单调时钟，单位为毫秒。 */
internal class LoginLimiter {
    private val history = mutableMapOf<UUID, ArrayDeque<Long>>()
    private val blockedUntil = mutableMapOf<UUID, Long>()
    private val global = ArrayDeque<Long>()
    private val active = mutableSetOf<UUID>()

    private fun ArrayDeque<Long>.expire(now: Long, window: Long) {
        while (isNotEmpty() && now - first >= window) removeFirst()
    }

    // 打开菜单前也检查，避免反复构建菜单或覆盖当前有效的二维码。
    fun denial(id: UUID, now: Long, limits: LoginLimits): String? {
        if (id in active) return "busy"
        if (blockedUntil[id]?.let { now < it } == true) return "blocked"
        val recent = history[id]
        if (recent != null) {
            if (recent.isNotEmpty() && now - recent.last < limits.cooldown * 1000L) return "cooldown"
            recent.expire(now, 60_000)
            if (recent.size >= limits.maxPerMinute) {
                blockedUntil[id] = now + limits.blockDuration * 1000L
                return "blocked"
            }
        }
        global.expire(now, 1000)
        if (active.size >= limits.maxConcurrent || global.size >= limits.globalPerSecond) return "overloaded"
        return null
    }

    fun acquireQr(id: UUID, now: Long, limits: LoginLimits): String? {
        denial(id, now, limits)?.let { return it }
        history.getOrPut(id) { ArrayDeque() }.addLast(now)
        global.addLast(now)
        active.add(id)
        return null
    }

    // 轮询只占并发名额，不计入生成二维码的频率。
    fun acquirePoll(id: UUID, limits: LoginLimits): Boolean =
        active.size < limits.maxConcurrent && active.add(id)

    fun release(id: UUID) {
        active.remove(id)
    }

    fun cleanup(now: Long, limits: LoginLimits) {
        blockedUntil.entries.removeIf { now >= it.value }
        history.entries.removeIf { (_, times) ->
            times.isEmpty() || now - times.last >= maxOf(60_000L, limits.cooldown * 1000L)
        }
        global.expire(now, 1000)
    }
}
