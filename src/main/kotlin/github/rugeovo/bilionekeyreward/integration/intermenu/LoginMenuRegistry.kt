package github.rugeovo.bilionekeyreward.integration.intermenu

import github.rugeovo.bilionekeyreward.config.MenuLayout
import github.rugeovo.bilionekeyreward.config.Settings
import github.rugeovo.intermenu.api.InterMenuAPI
import github.rugeovo.intermenu.api.extension.Registration
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import taboolib.common.platform.function.console
import taboolib.common.platform.function.submit
import taboolib.common.platform.function.warning
import taboolib.module.configuration.Config
import taboolib.module.configuration.ConfigFile
import taboolib.platform.util.bukkitPlugin

object LoginMenuRegistry {
    private const val PATH = "menus/login.yml"
    private const val QR = "craftengine:bokr:qrcode"
    private const val TRANSPARENT = "craftengine:bokr:transparent"

    @Config(PATH, autoReload = true)
    lateinit var file: ConfigFile

    private var registration: Registration? = null
    private class Definition(val yaml: String, val requiredItems: Set<String>)
    private var previous: Definition? = null

    internal val id get() = registration?.key
    internal val requiredItems get() = previous?.requiredItems.orEmpty()

    internal fun start(api: InterMenuAPI) {
        file.onReload {
            submit {
                if (bukkitPlugin.isEnabled) reload(api)
            }
        }
        reload(api)
    }

    private fun prepare(yaml: String): Definition {
        val config = YamlConfiguration().apply { loadFromString(yaml) }
        MenuLayout(config.getStringList("layout"))
        val variants = requireNotNull(config.getConfigurationSection("icons.Q.icons")) { "缺少 icons.Q.icons" }
        val displays = variants.getKeys(false).mapNotNull { variants.getConfigurationSection("$it.display") }
        val loading = requireNotNull(config.getConfigurationSection("icons.Q.display")) { "缺少 icons.Q.display" }
        val close = requireNotNull(config.getConfigurationSection("icons.C.display")) { "缺少 icons.C.display" }

        // 旧版默认配置只在内存中迁移，保留用户的布局、提示和其他图标。
        val required = mutableSetOf<String>()
        for (display in displays + loading + close) {
            if (display.identifier() == "bokr:qrcode") {
                display.set("itembase", QR)
                display.set("material", null)
            } else if (!display.contains("itembase") && display.getString("itemModel") == "bokr:transparent"
                && display.getString("material") in setOf("CLOCK", "PAPER", "BARRIER")) {
                display.set("itembase", TRANSPARENT)
                display.set("material", null)
                display.set("itemModel", null)
            }
            val item = display.identifier()
            if (item.startsWith("craftengine:bokr:")) required.add(item)
        }

        val qr = displays.firstOrNull { it.identifier() == QR } ?: variants.getConfigurationSection("20.display")
        require(qr != null && ':' in qr.identifier()) { "请在二维码子图标中配置 InterMenu 外部物品" }
        qr.set("customModelData.colors", QrColors.placeholders)
        return Definition(config.saveToString(), required)
    }

    private fun ConfigurationSection.identifier() = getString("itembase") ?: getString("material").orEmpty()

    private fun reload(api: InterMenuAPI) {
        val old = previous
        try {
            val next = prepare(bukkitPlugin.dataFolder.resolve(PATH).readText())
            if (next.yaml == old?.yaml) return
            // v1 不允许重复注册同名菜单。解析新配置失败时恢复最后可用的定义。
            registration?.close()
            registration = null
            registration = api.registerMenu(bukkitPlugin, "login", next.yaml)
            previous = next
            if (old != null) console().sendMessage(Settings.messages.reloaded(PATH))
        } catch (error: Exception) {
            warning("$PATH 加载失败：${error.message}")
            if (registration == null && old != null) {
                registration = api.registerMenu(bukkitPlugin, "login", old.yaml)
            }
        }
    }

    internal fun stop() {
        registration?.close()
        registration = null
        previous = null
    }
}
