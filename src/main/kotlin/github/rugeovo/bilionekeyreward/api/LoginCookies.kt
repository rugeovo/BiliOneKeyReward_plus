package github.rugeovo.bilionekeyreward.api

import github.rugeovo.bilionekeyreward.auth.Credentials

internal object LoginCookies {
    fun parse(headers: List<String>): Credentials {
        val cookies = headers.map { it.substringBefore(';') }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=', "").trim() }
        require(!cookies["SESSDATA"].isNullOrBlank())
        val uid = cookies.getValue("DedeUserID")
        require(uid.toLong() > 0)
        val cookie = cookies.entries.joinToString("; ") { it.key + "=" + it.value }
        return Credentials(cookie, uid)
    }
}
