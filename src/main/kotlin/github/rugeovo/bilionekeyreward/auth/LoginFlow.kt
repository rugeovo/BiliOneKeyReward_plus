package github.rugeovo.bilionekeyreward.auth

import com.google.zxing.WriterException
import github.rugeovo.bilionekeyreward.api.LoginApi
import github.rugeovo.bilionekeyreward.config.Settings
import github.rugeovo.bilionekeyreward.integration.runScript
import github.rugeovo.bilionekeyreward.qr.QrEncoder
import org.bukkit.entity.Player
import taboolib.common.platform.function.submit

internal class LoginFlow(
    private val player: Player,
    private val gate: RequestGate,
    private val isOpen: () -> Boolean,
    private val display: (BooleanArray) -> Unit,
    private val fail: (String) -> Unit,
    private val success: (Credentials) -> Unit
) {
    fun start(loading: () -> Unit): Boolean {
        if (!LoginRequests.acquireQr(player)) return false
        val token = gate.refresh()
        request(token, {
            val challenge = LoginApi.generate()
            challenge.key to QrEncoder.encode(challenge.url)
        }) { (key, bits) ->
            display(bits)
            poll(token, key, Settings.login.attempts)
        }
        loading()
        return true
    }

    private fun current(token: Int) = gate.current(token) && isOpen()

    private fun <T> request(token: Int, work: () -> T, accept: (T) -> Unit) {
        LoginRequests.dispatch(player, work) { result ->
            if (!current(token)) return@dispatch
            result.fold(accept) { error ->
                gate.invalidate()
                fail(if (error is WriterException) "登录链接超出二维码容量，请联系管理员"
                    else Settings.messages.loginFailed)
            }
        }
    }

    private fun poll(token: Int, key: String, remaining: Int) {
        submit(delay = Settings.login.waitTicks) {
            if (!current(token)) return@submit
            if (!LoginRequests.acquirePoll(player)) {
                // 不排队，不额外延长登录期限。下一次定时轮询再尝试。
                if (remaining > 1) poll(token, key, remaining - 1)
                else fail(Settings.messages.rateLimit.getValue("overloaded"))
                return@submit
            }
            request(token, { LoginApi.poll(key) }) { result ->
                val code = result.code
                Settings.login.pollAction(code)?.let {
                    player.runScript(it, "code" to code, "counter" to remaining)
                }
                // 自定义脚本可能已经关闭或替换了菜单。
                if (!current(token)) return@request
                when {
                    result.credentials != null -> {
                        Sessions[player.uniqueId] = result.credentials
                        success(result.credentials)
                    }
                    code == 86038 || remaining <= 1 -> fail("扫码已过期或超时，请点击重试按钮刷新")
                    code == 86101 || code == 86090 -> poll(token, key, remaining - 1)
                    else -> fail(Settings.messages.loginFailed)
                }
            }
        }
    }
}
