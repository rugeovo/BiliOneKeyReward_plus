package github.rugeovo.bilionekeyreward.config

import github.rugeovo.bilionekeyreward.reward.RewardRules
import taboolib.library.configuration.ConfigurationSection

internal class VideoSettings(section: ConfigurationSection) {
    val rules = RewardRules(
        attention = section.getBoolean("attention", false),
        coin = section.getInt("coin", 2),
        dislike = section.getBoolean("dislike", false),
        favorite = section.getBoolean("favorite", true),
        like = section.getBoolean("like", true)
    )
    val actions = section.getString("actions") ?: "tell color '&c服务器未配置奖励请联系管理员'"
    val deny = listOf("received", "attention", "coin", "dislike", "favorite", "like")
        .associateWith { section.getString("deny.$it")?.takeIf(String::isNotBlank) }
}
