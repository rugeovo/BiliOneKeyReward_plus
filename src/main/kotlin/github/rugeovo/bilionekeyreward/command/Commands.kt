package github.rugeovo.bilionekeyreward.command

import github.rugeovo.bilionekeyreward.auth.Sessions
import github.rugeovo.bilionekeyreward.config.Settings
import github.rugeovo.bilionekeyreward.integration.intermenu.InterMenuIntegration
import github.rugeovo.bilionekeyreward.reward.receiveReward
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import taboolib.common.platform.command.*

@CommandHeader(name = "bilionekeyreward", aliases = ["bokr"], permission = "bilionekeyreward.main")
object Commands {
    @CommandBody(permission = "bokr.login")
    val login = subCommand {
        execute<Player> { player, _, _ -> InterMenuIntegration.open(player) }
    }

    @CommandBody(permission = "bokr.receive", permissionDefault = PermissionDefault.OP)
    val receive = subCommand {
        dynamic("player") {
            suggestion<CommandSender>(uncheck = true) { _, _ -> Bukkit.getOnlinePlayers().map { it.name } }
            dynamic("bvid") {
                suggestion<CommandSender>(uncheck = true) { _, _ -> Settings.videos.keys.toList() }
                execute<CommandSender> { sender, context, _ ->
                    val player = Bukkit.getPlayerExact(context["player"])
                        ?: return@execute sender.sendMessage("玩家不在线")
                    val id = context["bvid"]
                    if (!Settings.videos.containsKey(id)) {
                        return@execute sender.sendMessage(Settings.messages.invalidVideo)
                    }
                    val auth = Sessions[player.uniqueId]
                    if (auth == null) {
                        InterMenuIntegration.open(player) { receiveReward(player, id, it) }
                    } else {
                        receiveReward(player, id, auth)
                    }
                }
            }
        }
    }
}

