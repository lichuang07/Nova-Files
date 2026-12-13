package dev.cluvex.strata.ui.nova

import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween

/**
 * Nova Files 统一动效 token。
 *
 * v2.1 扁平化：去除弹性/回弹曲线，统一使用克制的标准缓动，
 * 时长收敛，观感干净利落。
 */
object NovaMotion {
    const val FAST_MS = 140
    const val MEDIUM_MS = 220
    const val SLOW_MS = 360
    const val HERO_MS = 420

    fun <T> fast(): FiniteAnimationSpec<T> = tween(durationMillis = FAST_MS, easing = EaseOut)
    fun <T> medium(): FiniteAnimationSpec<T> = tween(durationMillis = MEDIUM_MS, easing = EaseOut)
    fun <T> slow(): FiniteAnimationSpec<T> = tween(durationMillis = SLOW_MS, easing = EaseOut)
    /** 兼容旧调用：不再回弹，改为简洁淡入曲线 */
    fun <T> springBack(): FiniteAnimationSpec<T> = tween(durationMillis = MEDIUM_MS, easing = EaseOut)
}
