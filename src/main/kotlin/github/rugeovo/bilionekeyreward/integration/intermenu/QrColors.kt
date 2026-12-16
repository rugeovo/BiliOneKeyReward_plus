package github.rugeovo.bilionekeyreward.integration.intermenu

import github.rugeovo.bilionekeyreward.qr.GridSpec

/** InterMenu 在每次绘制时逐项解析 customModelData.colors，索引与资源包的 tintindex 一致。 */
internal object QrColors {
    const val METHOD = "bokr_pixel"
    val placeholders = List(GridSpec.SIZE * GridSpec.SIZE) { "{$METHOD:$it}" }

    fun resolve(pixels: BooleanArray, argument: String): String? {
        val index = argument.toIntOrNull() ?: return null
        val black = pixels.getOrNull(index) ?: return null
        return if (black) "0" else "16777215"
    }
}
