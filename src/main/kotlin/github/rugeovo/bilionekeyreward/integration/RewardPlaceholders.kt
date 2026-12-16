package github.rugeovo.bilionekeyreward.integration

import github.rugeovo.bilionekeyreward.auth.Sessions
import github.rugeovo.bilionekeyreward.storage.RewardRepository
import org.bukkit.entity.Player
import taboolib.platform.compat.PlaceholderExpansion

object RewardPlaceholders : PlaceholderExpansion {
    override val identifier = "bokr"

    override fun onPlaceholderRequest(player: Player?, args: String): String {
        val session = player?.let { Sessions[it.uniqueId] } ?: return "false"
        if (args == "login") return "true"
        val id = args.substringAfter(':', "")
        return (id.isNotEmpty() && RewardRepository.hasClaimed(session.userId, id)).toString()
    }
}
