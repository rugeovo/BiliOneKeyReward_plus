package github.rugeovo.bilionekeyreward.auth

import github.rugeovo.bilionekeyreward.config.Settings
import org.bukkit.entity.Player
import taboolib.common.platform.function.submit
import java.util.UUID

/** 所有菜单和登录入口共用一个限流器，玩家退出时仍保留限流记录。 */
internal object LoginRequests {
    private val limiter = LoginLimiter()
    private val notices = mutableMapOf<UUID, Long>()

    private fun now() = System.nanoTime() / 1_000_000L

    fun initialize() {
        submit(delay = 1200L, period = 1200L) {
            val time = now()
            limiter.cleanup(time, Settings.login.limits)
            notices.entries.removeIf { time - it.value >= 1000 }
        }
    }

    fun canOpen(player: Player) =
        allowed(player, limiter.denial(player.uniqueId, now(), Settings.login.limits))

    fun acquireQr(player: Player) =
        allowed(player, limiter.acquireQr(player.uniqueId, now(), Settings.login.limits))

    fun acquirePoll(player: Player) = limiter.acquirePoll(player.uniqueId, Settings.login.limits)

    // 释放必须先于视图检查，旧菜单的请求也占用并发名额。
    fun <T> dispatch(player: Player, work: () -> T, complete: (Result<T>) -> Unit) {
        val id = player.uniqueId
        try {
            submit(async = true) {
                val result = runCatching(work)
                submit {
                    limiter.release(id)
                    complete(result)
                }
            }
        } catch (error: Exception) {
            limiter.release(id)
            throw error
        }
    }

    private fun allowed(player: Player, reason: String?): Boolean {
        if (reason == null) return true
        val time = now()
        val id = player.uniqueId
        if (notices[id]?.let { time - it < 1000 } != true) {
            notices[id] = time
            player.sendMessage(Settings.messages.rateLimit.getValue(reason))
        }
        return false
    }
}

