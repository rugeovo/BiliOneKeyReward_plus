package github.rugeovo.bilionekeyreward.integration.intermenu

import github.rugeovo.bilionekeyreward.auth.Credentials
import github.rugeovo.bilionekeyreward.auth.LoginRequests
import github.rugeovo.intermenu.api.InterMenuAPI
import github.rugeovo.intermenu.api.extension.Registration
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import taboolib.platform.util.bukkitPlugin
import java.util.UUID

internal object InterMenuIntegration {
    private val views = mutableMapOf<UUID, LoginMenuController>()
    private val pending = mutableMapOf<UUID, String>()
    private val listener = LoginMenuListener(pending, views)
    private var colors: Registration? = null
    private lateinit var api: InterMenuAPI

    fun initialize() {
        api = InterMenuAPI.get().orElseThrow { IllegalStateException("请安装提供 API v1 的 InterMenu 主插件") }
        check(api.apiVersion == 1) { "需要 InterMenu API v1" }
        colors = api.registerPlaceholder(bukkitPlugin, QrColors.METHOD) { request ->
            if (request.icon.orElse(null) != 'Q' || request.menuId.orElse(null) != LoginMenuRegistry.id) {
                return@registerPlaceholder null
            }
            val player = request.player.orElse(null) ?: return@registerPlaceholder null
            val view = views[player.uniqueId] ?: return@registerPlaceholder null
            if (request.variables["bokrView"] != view.viewId) return@registerPlaceholder null
            val pixels = view.pixels ?: return@registerPlaceholder null
            QrColors.resolve(pixels, request.arguments)
        }
        bukkitPlugin.server.pluginManager.registerEvents(listener, bukkitPlugin)
        LoginMenuRegistry.start(api)
    }

    fun open(player: Player, onLogin: (Credentials) -> Unit = {}) {
        val menuId = LoginMenuRegistry.id ?: return player.sendMessage("扫码菜单不可用，请检查 menus/login.yml")
        val uuid = player.uniqueId
        if (uuid in pending || !LoginRequests.canOpen(player)) return
        // CraftEngine 在插件启用后异步加载资源。打开时检查，资源重载后即可重试。
        val missing = LoginMenuRegistry.requiredItems.firstOrNull { api.getItem(it, player).isEmpty }
        if (missing != null) {
            return player.sendMessage("扫码菜单缺少物品 $missing，请检查 CraftEngine/resources/bokr/configuration/items.yml")
        }
        val viewId = UUID.randomUUID().toString()
        pending[uuid] = viewId
        val variables = mapOf("bokrView" to viewId, "bokrState" to "loading")
        val opening = try {
            api.openMenu(player, menuId, variables)
        } catch (error: Exception) {
            pending.remove(uuid, viewId)
            bukkitPlugin.logger.warning("扫码菜单打开失败：${error.message}")
            return player.sendMessage("扫码菜单未能打开，请稍后重试")
        }
        opening.whenComplete { result, error ->
            if (!pending.remove(uuid, viewId) || !player.isOnline) return@whenComplete
            val session = result?.session?.orElse(null)
            if (error != null || session == null || !session.isActive) {
                player.sendMessage("扫码菜单未能打开，请稍后重试")
                return@whenComplete
            }
            val view = LoginMenuController(viewId, session, player, onLogin)
            views.put(uuid, view)?.invalidate()
            view.refresh(initial = true)
        }
    }

    fun shutdown() {
        pending.clear()
        HandlerList.unregisterAll(listener)
        views.values.toList().forEach {
            it.invalidate()
            if (it.session.isActive) it.session.close()
        }
        views.clear()
        LoginMenuRegistry.stop()
        colors?.close()
        colors = null
    }
}
