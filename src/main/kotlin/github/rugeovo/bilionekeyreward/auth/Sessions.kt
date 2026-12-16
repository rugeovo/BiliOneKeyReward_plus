package github.rugeovo.bilionekeyreward.auth

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal object Sessions {
    private val active = ConcurrentHashMap<UUID, Credentials>()

    operator fun get(id: UUID) = active[id]
    operator fun set(id: UUID, credentials: Credentials) {
        active[id] = credentials
    }

    fun remove(id: UUID) { active.remove(id) }
    fun clear() = active.clear()
}
