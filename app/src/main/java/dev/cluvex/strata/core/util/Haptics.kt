package dev.cluvex.strata.core.util

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * 触感反馈的全局开关，由「外观 → 触感反馈」驱动。
 *
 * v6.15：此前这个开关只写不读——拖动、吸附、长按照样震。所有触感统一走下面的
 * [emit]，设置里关掉后就真的不震了。
 */
object Haptics {

    @Volatile
    var enabled: Boolean = true
}

/** 尊重「触感反馈」设置的触感反馈。 */
fun HapticFeedback.emit(type: HapticFeedbackType) {
    if (Haptics.enabled) performHapticFeedback(type)
}
