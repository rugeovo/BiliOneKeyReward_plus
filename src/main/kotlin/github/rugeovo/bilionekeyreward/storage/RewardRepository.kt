package github.rugeovo.bilionekeyreward.storage

import taboolib.expansion.PersistentContainer
import taboolib.expansion.persistentContainer

internal object RewardRepository {
    private const val TABLE = "bokr_award_record"
    private var container: PersistentContainer? = null
    private val records get() = checkNotNull(container)[TABLE]

    fun open() {
        container = persistentContainer { new<RewardRecord>(TABLE) }
    }

    fun hasClaimed(userId: String, videoId: String) = records.get<RewardRecord> {
        "userid" eq userId
        "bvid" eq videoId
    }.isNotEmpty()

    fun insert(record: RewardRecord) {
        records.insert(listOf(record))
    }

    fun close() {
        container?.close()
        container = null
    }
}
