package github.rugeovo.bilionekeyreward.integration.intermenu

import github.rugeovo.bilionekeyreward.auth.Credentials
import github.rugeovo.bilionekeyreward.auth.LoginFlow
import github.rugeovo.bilionekeyreward.auth.RequestGate
import github.rugeovo.bilionekeyreward.config.Settings
import github.rugeovo.intermenu.api.MenuSession
import org.bukkit.entity.Player
import taboolib.common.platform.function.submit

internal class LoginMenuController(
    val viewId: String,
    val session: MenuSession,
    private val player: Player,
    onLogin: (Credentials) -> Unit
) {
    private val gate = RequestGate()
    private var scheduled = false
    var pixels: BooleanArray? = null
        private set

    private val flow = LoginFlow(player, gate, session::isActive,
        display = { render("ready", it) },
        fail = { message ->
            render("retry")
            player.sendMessage(message)
        },
        success = { credentials ->
            session.close()
            player.sendMessage(Settings.messages.loggedIn(credentials.userId))
            onLogin(credentials)
        }
    )

    fun refresh(initial: Boolean = false) {
        val accepted = flow.start { render("loading") }
        if (initial && !accepted) render("retry")
    }

    private fun render(state: String, qr: BooleanArray? = null) {
        if (!session.isActive) return
        pixels = qr
        session.setVariable("bokrState", state)
        session.refresh('Q')
    }

    fun click(icon: Char) {
        if (scheduled) return
        scheduled = true
        submit(delay = 1) {
            scheduled = false
            if (session.isActive) {
                if (icon == 'C') session.close() else refresh()
            }
        }
    }

    fun invalidate() {
        gate.invalidate()
        pixels = null
    }
}
