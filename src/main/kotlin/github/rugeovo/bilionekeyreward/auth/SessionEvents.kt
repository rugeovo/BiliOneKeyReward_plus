package github.rugeovo.bilionekeyreward.auth

import org.bukkit.event.player.PlayerQuitEvent
import taboolib.common.platform.event.SubscribeEvent

object SessionEvents {
    @SubscribeEvent
    fun quit(event: PlayerQuitEvent) {
        Sessions.remove(event.player.uniqueId)
    }
}
