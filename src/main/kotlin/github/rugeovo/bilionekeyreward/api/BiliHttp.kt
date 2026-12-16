package github.rugeovo.bilionekeyreward.api

import com.google.gson.JsonParser
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

internal object BiliHttp {
    private val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build()

    fun request(url: String, cookie: String? = null): HttpResponse<String> {
        val builder = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(12))
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .header("Referer", "https://www.bilibili.com/")
        if (cookie != null) builder.header("Cookie", cookie)
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString()).also {
            check(it.statusCode() == 200)
        }
    }

    fun HttpResponse<String>.data() = JsonParser.parseString(body()).asJsonObject.run {
        check(get("code").asInt == 0)
        getAsJsonObject("data")
    }
}
