package github.rugeovo.bilionekeyreward.api

import github.rugeovo.bilionekeyreward.api.BiliHttp.data
import github.rugeovo.bilionekeyreward.api.BiliHttp.request
import java.net.URLEncoder

internal object VideoApi {
    fun relation(id: String, cookie: String) = request(
        "https://api.bilibili.com/x/web-interface/archive/relation?bvid=" + URLEncoder.encode(id, "UTF-8"), cookie
    ).data()
}
