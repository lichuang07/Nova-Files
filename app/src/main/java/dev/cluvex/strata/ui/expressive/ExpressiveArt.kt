package dev.cluvex.strata.ui.expressive

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import dev.cluvex.strata.R
import dev.cluvex.strata.core.art.Duotone
import dev.cluvex.strata.core.model.MotionStyle
import dev.cluvex.strata.ui.theme.LocalAppearance
import kotlin.math.min

enum class Art(val resource: String) {
    WELCOME("art_welcome"),
    EMPTY_FOLDER("art_empty_folder"),
    EMPTY_BIN("art_empty_bin"),
}

@DrawableRes
fun Art.drawable(): Int = when (this) {
    Art.WELCOME -> R.drawable.art_welcome
    Art.EMPTY_FOLDER -> R.drawable.art_empty_folder
    Art.EMPTY_BIN -> R.drawable.art_empty_bin
}

enum class ArtTone { PRIMARY, SECONDARY, TERTIARY, ERROR }

@androidx.compose.runtime.Immutable
data class ToneColors(
    val deep: Color,
    val light: Color,
    val accent: Color,
    val container: Color,
    val onContainer: Color,
    val backdrop: Color,
)

@Composable
fun ArtTone.colors(): ToneColors {
    val c = MaterialTheme.colorScheme
    return remember(this, c) {
        val (main, container, onContainer) = when (this) {
            ArtTone.PRIMARY -> Triple(c.primary, c.primaryContainer, c.onPrimaryContainer)
            ArtTone.SECONDARY -> Triple(c.secondary, c.secondaryContainer, c.onSecondaryContainer)
            ArtTone.TERTIARY -> Triple(c.tertiary, c.tertiaryContainer, c.onTertiaryContainer)
            ArtTone.ERROR -> Triple(c.error, c.errorContainer, c.onErrorContainer)
        }
        val deep = if (main.luminance() < container.luminance()) main else container
        val light = if (main.luminance() < container.luminance()) container else main
        ToneColors(deep = deep, light = light, accent = main, container = container, onContainer = onContainer, backdrop = light)
    }
}

/**
 * v4.0 扁平化：插画形状统一为柔和圆角多边形。
 * 保留 List<RoundedPolygon> 签名仅为兼容各调用点传入的 shapes 参数，
 * 新的 ExpressiveHero 已不再做形变/旋转，因此实际视觉不受其影响。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object HeroShapes {
    // 用 Material3 预置的圆/方，避免异形；新 ExpressiveHero 已不使用形变。
    private val softSquare: RoundedPolygon = androidx.compose.material3.MaterialShapes.Square
    private val softCircle: RoundedPolygon = androidx.compose.material3.MaterialShapes.Circle
    val calm: List<RoundedPolygon> = listOf(softSquare, softCircle)
    val happy: List<RoundedPolygon> = listOf(softCircle, softSquare)
    val alert: List<RoundedPolygon> = listOf(softSquare, softCircle)
    val danger: List<RoundedPolygon> = listOf(softCircle, softSquare)
}

/**
 * Nova 空状态/结果插画（v4.0 扁平）。
 * 纯色圆角容器 + 图标/插画 + 简洁淡入；无变形、无旋转、无粒子闪烁。
 * 保留 art/icon/picture/tone/size/shapes 全部参数以兼容调用点。
 */
@Composable
fun ExpressiveHero(
    modifier: Modifier = Modifier,
    art: Art? = null,
    icon: ImageVector? = null,
    picture: ImageBitmap? = null,
    tone: ArtTone = ArtTone.PRIMARY,
    size: Dp = 112.dp,
    @Suppress("UNUSED_PARAMETER") shapes: List<RoundedPolygon> = HeroShapes.calm,
) {
    val colors = tone.colors()
    val reduced = LocalAppearance.current.motion == MotionStyle.REDUCED
    val appear = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f) }
    val tag = art?.resource ?: if (picture != null) "picture" else "icon"
    Box(
        modifier
            .size(size)
            .testTag("hero-$tag")
            .graphicsLayer { alpha = appear.value.coerceIn(0f, 1f) }
            .clip(MaterialTheme.shapes.large)
            .background(colors.container),
        contentAlignment = Alignment.Center,
    ) {
        when {
            art != null -> {
                val filter = remember(colors.deep, colors.light) {
                    ColorFilter.colorMatrix(ColorMatrix(Duotone.matrix(colors.deep.toArgb(), colors.light.toArgb())))
                }
                Image(painterResource(art.drawable()), contentDescription = null, modifier = Modifier.fillMaxSize(0.82f), colorFilter = filter)
            }
            picture != null -> Image(picture, contentDescription = null, modifier = Modifier.fillMaxSize(0.5f).clip(MaterialTheme.shapes.medium))
            icon != null -> Icon(icon, contentDescription = null, modifier = Modifier.size(size * 0.42f), tint = colors.onContainer)
        }
    }
}

@Composable
fun ExpressiveEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    art: Art? = null,
    icon: ImageVector? = null,
    tone: ArtTone = ArtTone.PRIMARY,
    body: String? = null,
    maxHero: Dp = 168.dp,
    shapes: List<RoundedPolygon> = HeroShapes.calm,
    action: (@Composable () -> Unit)? = null,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val hero = if (maxWidth == Dp.Infinity) maxHero else minOf(maxHero, maxWidth * 0.6f)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ExpressiveHero(art = art, icon = icon, tone = tone, size = hero, shapes = shapes)
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = if (tone == ArtTone.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            if (body != null) {
                Text(body, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            action?.invoke()
        }
    }
}
