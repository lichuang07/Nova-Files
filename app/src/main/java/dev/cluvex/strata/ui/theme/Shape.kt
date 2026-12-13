package dev.cluvex.strata.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.cluvex.strata.core.model.IconShape

fun strataShapes(scale: Float): Shapes {
    fun r(dp: Int) = RoundedCornerShape((dp * scale).coerceAtLeast(2f).dp)
    return Shapes(
        extraSmall = r(8),
        small = r(12),
        medium = r(16),
        large = r(24),
        extraLarge = r(32),
        largeIncreased = r(28),
        extraLargeIncreased = r(36),
        extraExtraLarge = r(48),
    )
}

val StrataShapes = strataShapes(1f)

/**
 * v4.0 扁平化：所有图标形状统一收敛为圆角/圆形。
 * 保留全部枚举项以兼容已持久化的用户选择，但不再渲染 Expressive 异形。
 */
@Composable
fun IconShape.toShape(): Shape = when (this) {
    IconShape.CIRCLE -> CircleShape
    else -> RoundedCornerShape(30)
}
