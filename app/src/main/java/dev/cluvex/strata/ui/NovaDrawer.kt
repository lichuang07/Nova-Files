package dev.cluvex.strata.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** 抽屉宽度，与 Material3 ModalDrawerSheet 默认宽度一致。 */
internal val NovaDrawerWidth = 300.dp

/**
 * 跟手抽屉状态：progress = 0 完全关闭、1 完全打开。
 * 手势期间可直接 [snap] 实时更新进度，松手再 [open] / [close] 吸附。
 */
class NovaDrawerState internal constructor() {
    var progress by mutableFloatStateOf(0f)
        private set

    val isOpen: Boolean get() = progress >= 0.5f
    val targetValue: DrawerValue get() = if (isOpen) DrawerValue.Open else DrawerValue.Closed
    val currentValue: DrawerValue get() = if (progress <= 0.01f) DrawerValue.Closed else DrawerValue.Open

    /**
     * 跟手设置进度，不播放动画。
     * v6.13：同时让正在跑的吸附动画失效（见 [generation]）——否则手指在吸附动画
     * 尚未结束时开始拖动，动画会继续覆写 progress，表现为"拖不动/抖动"。
     */
    fun snap(value: Float) {
        generation++
        progress = value.coerceIn(0f, 1f)
    }

    suspend fun open() = animateTo(1f)
    suspend fun close() = animateTo(0f)

    /**
     * 单一 Animatable 驱动：并发调用 open()/close() 时 Compose 会自动取消上一个动画。
     * 旧实现每次新建 Animatable，两个协程会同时每帧写 progress，导致抽屉抖动或卡在半开。
     */
    private val anim = Animatable(0f)

    /** 手势代次：snap 一加一，正在跑的动画就不再写 progress，跟手永远优先。 */
    private var generation = 0

    private suspend fun animateTo(target: Float) {
        val gen = ++generation
        anim.snapTo(progress)
        anim.animateTo(target, tween(260, easing = EaseOut)) {
            if (gen == generation) progress = value
        }
    }
}

@Composable
fun rememberNovaDrawerState(): NovaDrawerState = remember { NovaDrawerState() }

/**
 * 跟手抽屉容器：右滑时抽屉直接跟手从左侧滑出，主内容不位移；松手按 50% 阈值吸附。
 * 用法与 ModalNavigationDrawer 一致——最后一个 lambda 是主内容。
 */
@Composable
fun NovaModalDrawer(
    state: NovaDrawerState,
    drawerContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val widthPx = with(density) { NovaDrawerWidth.toPx() }.coerceAtLeast(1f)
    val scope = rememberCoroutineScope()
    val progress = state.progress
    // RTL 语言下面板改从右侧滑入，方向与位移一并取反
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) { content() }

        if (progress > 0f) {
            // 遮罩：点击关闭；横向拖动同样跟手调节抽屉进度
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f * progress))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = { scope.launch { state.close() } },
                    )
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, amount -> state.snap(state.progress + amount / widthPx) },
                            onDragEnd = { scope.launch { if (state.isOpen) state.open() else state.close() } },
                            onDragCancel = { scope.launch { state.close() } },
                        )
                    },
            )
            // 抽屉面板：translationX = (进度 - 1) × 宽度，手指推多少就露出多少。
            // RTL 下面板靠右、位移取反，否则会从左侧滑出并盖住错误的一边。
            Box(
                Modifier
                    .fillMaxHeight()
                    .width(NovaDrawerWidth)
                    .align(if (rtl) Alignment.TopEnd else Alignment.TopStart)
                    .graphicsLayer { translationX = (progress - 1f) * widthPx * if (rtl) -1f else 1f }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, amount -> state.snap(state.progress + amount / widthPx) },
                            onDragEnd = { scope.launch { if (state.isOpen) state.open() else state.close() } },
                            onDragCancel = { scope.launch { state.close() } },
                        )
                    },
            ) {
                drawerContent()
            }
        }
    }
}
