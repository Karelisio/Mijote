package com.karelisio.mijote.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.data.settings.Settings

/** Haptic feedback of the app's actions, silent when "Haptic feedback" is off (polished in milestone 9). */
class Haptics(private val feedback: HapticFeedback, private val enabled: () -> Boolean) {
    /** A light tick: a box checked, a step moved. */
    fun tick() = perform(HapticFeedbackType.SegmentTick)

    /** Something was done: added, sent, saved. */
    fun confirm() = perform(HapticFeedbackType.Confirm)

    /** Nothing was done, or it failed. */
    fun reject() = perform(HapticFeedbackType.Reject)

    private fun perform(type: HapticFeedbackType) {
        if (enabled()) feedback.performHapticFeedback(type)
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val settings by appContainer().settings.settings.collectAsStateWithLifecycle(Settings())
    val enabled by rememberUpdatedState(settings.hapticsEnabled)
    val feedback = LocalHapticFeedback.current
    return remember(feedback) { Haptics(feedback) { enabled } }
}
