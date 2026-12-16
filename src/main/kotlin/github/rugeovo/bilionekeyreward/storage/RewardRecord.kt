package github.rugeovo.bilionekeyreward.storage

// 数据库列名与现有 bokr_award_record 表保持一致。
data class RewardRecord(val name: String, val userid: String, val bvid: String, val time: String)
