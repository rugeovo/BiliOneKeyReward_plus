package github.rugeovo.bilionekeyreward.config

import taboolib.library.configuration.ConfigurationSection
import taboolib.module.chat.colored

internal class Messages(lang: ConfigurationSection) {
    private val prefix = lang.getString("prefix") ?: "&3[BiliOneKeyReward]"
    private val login = lang.getString("login.true") ?: "{prefix} &a已绑定B站账户 &e{userID}"
    private val reload = lang.getString("reload") ?: "{prefix} &7配置文件 &a{fileName} &7已重载"
    val rateLimit = mapOf(
        "busy" to format(lang.getString("rateLimit.busy") ?: "{prefix} &e登录请求处理中，请稍候"),
        "cooldown" to format(lang.getString("rateLimit.cooldown") ?: "{prefix} &e二维码刷新冷却中，请稍候"),
        "blocked" to format(lang.getString("rateLimit.blocked") ?: "{prefix} &c获取二维码过于频繁，请稍后再试"),
        "overloaded" to format(lang.getString("rateLimit.overloaded") ?: "{prefix} &e登录服务繁忙，请稍后再试")
    )
    val loginFailed = format(lang.getString("login.false") ?: "{prefix} &c扫码绑定失败")
    val invalidVideo = format(lang.getString("getBvidFalse") ?: "{prefix} &c获取视频信息失败")
    val relationFailed = format(lang.getString("getUserFalse") ?: "{prefix} &c获取用户对视频的操作失败")

    fun loggedIn(userId: String) = format(login.replace("{userID}", userId))
    fun reloaded(file: String) = format(reload.replace("{fileName}", file))
    private fun format(value: String) = value.replace("{prefix}", prefix).colored()
}

