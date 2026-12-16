package github.rugeovo.bilionekeyreward.config

import taboolib.library.configuration.ConfigurationSection

internal class LoginSettings(config: ConfigurationSection) {
    private fun positive(config: ConfigurationSection, key: String, default: Int) =
        config.getInt("biliLogin.rateLimit.$key", default).takeIf { it > 0 } ?: default

    val limits = LoginLimits().let { defaults ->
        LoginLimits(
            cooldown = positive(config, "cooldown", defaults.cooldown),
            maxPerMinute = positive(config, "maxPerMinute", defaults.maxPerMinute),
            globalPerSecond = positive(config, "globalPerSecond", defaults.globalPerSecond),
            maxConcurrent = positive(config, "maxConcurrent", defaults.maxConcurrent),
            blockDuration = positive(config, "blockDuration", defaults.blockDuration)
        )
    }

    val waitTicks = config.getLong("biliLogin.loginPoll.waitTime").takeIf { it > 0 } ?: 100L
    val attempts = config.getInt("biliLogin.loginPoll.number", 30).takeIf { it > 0 } ?: 30

    private val pollPath = "biliLogin.loginPoll.pollAction"
    private val scripts = if (config.getBoolean("$pollPath.enable", true)) {
        mapOf(
            86038 to config.getString("$pollPath.actions.expired"),
            86101 to config.getString("$pollPath.actions.waiting"),
            86090 to config.getString("$pollPath.actions.scanned"),
            0 to config.getString("$pollPath.actions.success")
        )
    } else emptyMap()

    fun pollAction(code: Int): String? = scripts[code]?.takeIf { it.isNotBlank() }
}

