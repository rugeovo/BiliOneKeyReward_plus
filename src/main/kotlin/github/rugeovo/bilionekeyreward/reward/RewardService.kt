package github.rugeovo.bilionekeyreward.reward

import github.rugeovo.bilionekeyreward.api.VideoApi
import github.rugeovo.bilionekeyreward.auth.Credentials
import github.rugeovo.bilionekeyreward.auth.Sessions
import github.rugeovo.bilionekeyreward.config.Settings
import github.rugeovo.bilionekeyreward.integration.runScript
import github.rugeovo.bilionekeyreward.storage.RewardRecord
import github.rugeovo.bilionekeyreward.storage.RewardRepository
import org.bukkit.entity.Player
import taboolib.common.platform.function.submit
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// 只在主线程读写。按 B 站账号和视频防止并发重复领取。
private val pending = mutableSetOf<Pair<String, String>>()
private val timeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm")

internal fun receiveReward(player: Player, id: String, auth: Credentials) {
    val video = Settings.videos[id] ?: return
    val claim = auth.userId to id
    if (!pending.add(claim)) return player.sendMessage("正在核验领取条件，请稍候")
    val uuid = player.uniqueId
    submit(async = true) {
        val result = runCatching {
            if (RewardRepository.hasClaimed(auth.userId, id)) "received"
            else video.rules.denialFor(VideoApi.relation(id, auth.cookie))
        }
        submit finish@{
            try {
                if (!player.isOnline || Sessions[uuid] !== auth || Settings.videos[id] !== video) return@finish
                val denial = result.getOrElse {
                    player.sendMessage(Settings.messages.relationFailed)
                    return@finish
                }
                if (denial != null) {
                    video.deny[denial]?.let { player.runScript(it, "behavior" to denial) }
                    return@finish
                }
                val time = LocalDateTime.now().format(timeFormat)
                RewardRepository.insert(RewardRecord(player.name, auth.userId, id, time))
                player.runScript(video.actions, "behavior" to "all")
            } finally {
                pending.remove(claim)
            }
        }
    }
}
