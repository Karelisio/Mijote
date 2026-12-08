package com.karelisio.mijote.ui.common

import android.view.HapticFeedbackConstants
import org.junit.Assert.assertEquals
import org.junit.Test

/** The haptic rules: which constant for which action, the older fallbacks, and silence when off. */
class HapticsTest {
    private val played = mutableListOf<Pair<Int, Long>>()
    private var enabled = true

    private fun haptics(sdk: Int) = Haptics({ constant, delay -> played += constant to delay }, { enabled }, sdk)

    @Test
    fun recentAndroidUsesTheDedicatedConstants() {
        val h = haptics(sdk = 35)
        h.tick()
        h.toggle(true)
        h.toggle(false)
        h.confirm()
        h.reject()
        assertEquals(
            listOf(
                HapticFeedbackConstants.SEGMENT_TICK to 0L,
                HapticFeedbackConstants.TOGGLE_ON to 0L,
                HapticFeedbackConstants.TOGGLE_OFF to 0L,
                HapticFeedbackConstants.CONFIRM to 0L,
                HapticFeedbackConstants.REJECT to 0L,
            ),
            played,
        )
    }

    @Test
    fun olderAndroidFallsBackAndRejectBuzzesTwice() {
        val h = haptics(sdk = 29)
        h.tick()
        h.toggle(true)
        h.confirm()
        h.reject()
        assertEquals(
            listOf(
                HapticFeedbackConstants.CLOCK_TICK to 0L,
                HapticFeedbackConstants.CONTEXT_CLICK to 0L,
                HapticFeedbackConstants.LONG_PRESS to 0L,
                HapticFeedbackConstants.VIRTUAL_KEY to 0L,
                HapticFeedbackConstants.VIRTUAL_KEY to 110L,
            ),
            played,
        )
    }

    @Test
    fun silentWhenTheSettingIsOff() {
        enabled = false
        val h = haptics(sdk = 35)
        h.tick()
        h.toggle(true)
        h.confirm()
        h.reject()
        assertEquals(emptyList<Pair<Int, Long>>(), played)
        enabled = true
        h.confirm()
        assertEquals(listOf(HapticFeedbackConstants.CONFIRM to 0L), played)
    }
}
