package dev.cluvex.strata.ui.nova

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

/**
 * 扁平化卡片（Flat Card）。
 *
 * v2.1 起摒弃毛玻璃：使用实心主题表面 + 1dp 细描边，无模糊、无光晕、无渐变。
 * 参数签名保留以兼容既有调用（glowColor/glowAlpha 等不再产生视觉效果）。
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    glowColor: Color = NovaBrand.NebulaBright,
    glowAlpha: Float = 0.28f,
    surfaceAlpha: Float = 1f,
    strokeAlpha: Float = 0.10f,
    glowRadius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(shape)
            .background(scheme.surfaceContainerLow)
            .border(1.dp, scheme.outlineVariant.copy(alpha = strokeAlpha), shape)
    ) {
        content()
    }
}

/**
 * 扁平纯色横幅背景，用于首页/分析页顶部的视觉焦点区。
 */
@Composable
fun NebulaBackdrop(
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = alpha)),
        content = content,
    )
}
