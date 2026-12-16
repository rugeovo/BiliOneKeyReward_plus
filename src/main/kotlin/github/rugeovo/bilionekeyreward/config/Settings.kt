package github.rugeovo.bilionekeyreward.config

import taboolib.common.platform.function.console
import taboolib.module.configuration.Config
import taboolib.module.configuration.ConfigFile

object Settings {
    @Config("config.yml", autoReload = true)
    lateinit var config: ConfigFile

    @Config("lang.yml", autoReload = true)
    lateinit var lang: ConfigFile

    @Volatile
    internal lateinit var login: LoginSettings
        private set

    @Volatile
    internal lateinit var messages: Messages
        private set

    @Volatile
    internal var videos: Map<String, VideoSettings> = emptyMap()
        private set

    fun initialize() {
        messages = Messages(lang)
        reloadConfig()
        config.onReload {
            reloadConfig()
            console().sendMessage(messages.reloaded("config.yml"))
        }
        lang.onReload {
            messages = Messages(lang)
            console().sendMessage(messages.reloaded("lang.yml"))
        }
    }

    private fun reloadConfig() {
        val section = config.getConfigurationSection("bvids")
        val updated = section?.getKeys(false).orEmpty().mapNotNull { id ->
            section?.getConfigurationSection(id)?.let { id to VideoSettings(it) }
        }.toMap()
        login = LoginSettings(config)
        // 一次发布整张映射，避免异步读取时看到部分更新的配置。
        videos = updated
    }
}



