package github.rugeovo.bilionekeyreward.integration.intermenu

import github.rugeovo.intermenu.api.event.MenuClickEvent
import github.rugeovo.intermenu.api.event.MenuCloseEvent
import github.rugeovo.intermenu.api.event.MenuPreOpenEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID

internal class LoginMenuListener(
    private val pending: MutableMap<UUID, String>,
    private val views: MutableMap<UUID, LoginMenuController>
) : Listener {
    @EventHandler
    fun beforeOpen(event: MenuPreOpenEvent) {
        if (event.menuId != LoginMenuRegistry.id) return
        // 只允许通过已检查命令权限与限流的入口打开。
        val expected = pending[event.player.uniqueId]
        if (expected == null || event.variables["bokrView"] != expected) event.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true)
    fun click(event: MenuClickEvent) {
        if (event.session.menuId != LoginMenuRegistry.id) return
        val icon = event.icon
        // 未定义图标的槽位和玩家背包也需要锁定。其他已配置图标交给 InterMenu。
        if (icon != null && icon != 'Q' && icon != 'C') return
        event.isCancelled = true
        if (icon == null || event.click !in listOf(ClickType.LEFT, ClickType.RIGHT)) return
        val view = views[event.player.uniqueId] ?: return
        if (view.session.isActive && event.session.getVariable("bokrView").orElse(null) == view.viewId) {
            view.click(icon)
        }
    }

    @EventHandler
    fun close(event: MenuCloseEvent) {
        val id = event.player.uniqueId
        val view = views[id] ?: return
        if (event.menuId == view.session.menuId && event.variables["bokrView"] == view.viewId) {
            views.remove(id)?.invalidate()
        }
    }

    @EventHandler
    fun quit(event: PlayerQuitEvent) {
        pending.remove(event.player.uniqueId)
        views.remove(event.player.uniqueId)?.invalidate()
    }
}
