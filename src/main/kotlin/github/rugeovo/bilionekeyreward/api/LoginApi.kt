package github.rugeovo.bilionekeyreward.api

import github.rugeovo.bilionekeyreward.api.BiliHttp.data
import github.rugeovo.bilionekeyreward.api.BiliHttp.request
import java.net.URI
import java.net.URLEncoder

internal object LoginApi {
    private const val BASE = "https://passport.bilibili.com/x/passport-login/web/qrcode/"

    fun generate(): LoginChallenge {
        val data = request(BASE + "generate?source=main-fe-header&go_url=https%3A%2F%2Fwww.bilibili.com%2F&web_location=333.1007").data()
        val url = data.get("url").asString
        val uri = URI.create(url)
        require(uri.scheme == "https" && (uri.host == "bilibili.com" || uri.host?.endsWith(".bilibili.com") == true))
        return LoginChallenge(data.get("qrcode_key").asString, url)
    }

    fun poll(key: String): PollResult {
        val response = request(BASE + "poll?qrcode_key=" + URLEncoder.encode(key, "UTF-8") +
            "&source=main-fe-header&web_location=333.1007")
        val code = response.data().get("code").asInt
        if (code != 0) return PollResult(code)
        return PollResult(code, LoginCookies.parse(response.headers().allValues("Set-Cookie")))
    }
}

