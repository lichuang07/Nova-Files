package dev.cluvex.strata.ui.nova

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Nova Files v4.0 设计语言 —— 浅色蓝青 · 简约扁平。
 *
 * 品牌主色为科技蓝（#1565C0），辅色为青（#00897B）。
 * 品牌色只作「克制点缀」（选中态、强调图标、进度），
 * 大面积背景交还给 Material 主题的中性浅色。
 */
object NovaBrand {
    // 品牌主色（科技蓝）—— 选中态与关键强调
    val Nebula = Color(0xFF1565C0)
    val NebulaBright = Color(0xFF1976D2)
    val NebulaDeep = Color(0xFF0D47A1)
    val NebulaGlow = Color(0xFF42A5F5)

    // 辅色（青）—— 正向/存储等语义
    val Aurora = Color(0xFF00897B)
    val AuroraDeep = Color(0xFF00695F)

    // 点缀色（琥珀/玫红）
    val Stardust = Color(0xFFF9A825)
    val Rose = Color(0xFFD81B60)

    // 中性浅色底（扁平化后由 Material 主题接管，保留常量兼容旧引用）
    val SpaceBlack = Color(0xFF1A1C1E)
    val SpaceNavy = Color(0xFFF7F9FC)
    val SpaceSlate = Color(0xFFEEF2F7)

    // 兼容别名：旧代码仍引用这些渐变，但新 UI 不再使用；色值已更新为蓝青。
    val nebulaGradient = Brush.linearGradient(listOf(NebulaBright, Nebula))
    val auroraGradient = Brush.linearGradient(listOf(Aurora, NebulaBright))
    val sunsetGradient = Brush.linearGradient(listOf(Rose, Stardust))
    val deepSpaceGradient = Brush.linearGradient(listOf(SpaceNavy, SpaceSlate))

    /** 分类图标色相（图片/视频/音频/文档/APK/压缩包）—— 与蓝青主色协调。 */
    val categoryColors = listOf(
        Color(0xFFD81B60), // 图片 - 玫红
        Color(0xFF7E57C2), // 视频 - 紫
        Color(0xFF00897B), // 音频 - 青
        Color(0xFF1565C0), // 文档 - 蓝
        Color(0xFFF9A825), // APK - 琥珀
        Color(0xFFE06A36), // 压缩包 - 橙
    )
}
