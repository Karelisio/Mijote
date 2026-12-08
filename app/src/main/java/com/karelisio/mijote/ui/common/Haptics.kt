package com.karelisio.mijote.ui.common

import android.annotation.SuppressLint
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.data.settings.Settings

/** Plays a [HapticFeedbackConstants] constant now, or after [delayMs] (a View in the app). */
fun interface HapticSink {
    fun perform(constant: Int, delayMs: Long)
}

/**
 * Haptic feedback of the app's actions, silent when "Interface vibrations" is off. Few and
 * meaningful: a light tick when the page changes, a crisp click when something is switched or
 * checked, a marked confirmation when something is done, a dry double buzz when it failed. The
 * newer constants fall back on older ones where Android does not know them (it would stay silent).
 */
@SuppressLint("InlinedApi") // Constants guarded by [sdk].
class Haptics(private val sink: HapticSink, private val enabled: () -> Boolean, private val sdk: Int = Build.VERSION.SDK_INT) {
    /** A light tick: a page, a tab, a step changed. */
    fun tick() = perform(if (sdk >= 34) HapticFeedbackConstants.SEGMENT_TICK else HapticFeedbackConstants.CLOCK_TICK)

    /** A crisp click: a switch, a checkbox, a favorite turned [on] or off. */
    fun toggle(on: Boolean) = perform(
        when {
            sdk < 34 -> HapticFeedbackConstants.CONTEXT_CLICK
            on -> HapticFeedbackConstants.TOGGLE_ON
            else -> HapticFeedbackConstants.TOGGLE_OFF
        },
    )

    /** Something was done: saved, added, sent, started. */
    fun confirm() = perform(if (sdk >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS)

    /** Nothing was done, or it failed: a dry double buzz (two spaced clicks before Android 11). */
    fun reject() {
        if (sdk >= 30) {
            perform(HapticFeedbackConstants.REJECT)
        } else {
            perform(HapticFeedbackConstants.VIRTUAL_KEY)
            perform(HapticFeedbackConstants.VIRTUAL_KEY, delayMs = 110)
        }
    }

    private fun perform(constant: Int, delayMs: Long = 0) {
        if (enabled()) sink.perform(constant, delayMs)
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val settings by appContainer().settings.settings.collectAsStateWithLifecycle(Settings())
    val enabled by rememberUpdatedState(settings.hapticsEnabled)
    val view = LocalView.current
    return remember(view) {
        val sink = HapticSink { constant, delayMs ->
            if (delayMs == 0L) view.performHapticFeedback(constant) else view.postDelayed({ view.performHapticFeedback(constant) }, delayMs)
        }
        Haptics(sink, { enabled })
    }
}
