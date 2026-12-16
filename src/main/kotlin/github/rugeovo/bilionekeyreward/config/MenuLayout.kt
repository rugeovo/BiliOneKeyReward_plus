package github.rugeovo.bilionekeyreward.config

import kotlin.math.abs

internal class MenuLayout(val rows: List<String>) {
    val qrSlot: Int

    init {
        require(rows.size in 3..6 && rows.all { it.length == 9 }) { "layout 需要 3 至 6 行，每行 9 格" }
        val cells = rows.joinToString("")
        require(cells.count { it == 'Q' } == 1 && cells.count { it == 'C' } == 1) {
            "layout 中 Q 和 C 各出现一次"
        }
        qrSlot = cells.indexOf('Q')
        val row = qrSlot / 9
        val col = qrSlot % 9
        require(col in 1..7 && row in 1..rows.size - 2 && cells.indices.all { slot ->
            slot == qrSlot || abs(slot % 9 - col) > 1 || abs(slot / 9 - row) > 1 || cells[slot] in " ."
        }) { "请为 Q 保留完整的 3×3 空间，其他图标须放在区域外" }
    }
}
