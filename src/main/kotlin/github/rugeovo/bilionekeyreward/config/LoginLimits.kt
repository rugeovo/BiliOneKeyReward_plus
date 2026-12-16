package github.rugeovo.bilionekeyreward.config

/** 频率与封禁时长以秒配置，变更配置不清空历史。 */
internal data class LoginLimits(
    val cooldown: Int = 5,
    val maxPerMinute: Int = 6,
    val globalPerSecond: Int = 5,
    val maxConcurrent: Int = 10,
    val blockDuration: Int = 60
)
