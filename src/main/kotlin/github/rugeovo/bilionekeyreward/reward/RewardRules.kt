package github.rugeovo.bilionekeyreward.reward

import com.google.gson.JsonObject

internal class RewardRules(
    private val attention: Boolean,
    private val coin: Int,
    private val dislike: Boolean,
    private val favorite: Boolean,
    private val like: Boolean
) {
    // 顺序决定多个条件同时未通过时，执行哪条 deny 脚本。
    fun denialFor(relation: JsonObject): String? = when {
        relation.get("attention").asBoolean != attention -> "attention"
        relation.get("coin").asInt < coin -> "coin"
        relation.get("dislike").asBoolean != dislike -> "dislike"
        relation.get("favorite").asBoolean != favorite -> "favorite"
        relation.get("like").asBoolean != like -> "like"
        else -> null
    }
}
