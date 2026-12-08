package com.karelisio.mijote.ui.common

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import com.karelisio.mijote.ui.cooking.TimerRing
import com.karelisio.mijote.ui.theme.MijoteTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** "Remove animations" is followed: read from the system, again on resume, and every animation stops. */
@RunWith(RobolectricTestRunner::class)
class MotionTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val resolver get() = compose.activity.contentResolver

    private fun animatorScale(scale: Float) = Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, scale)

    @After
    fun restore() {
        animatorScale(1f)
    }

    private fun nodes(text: String) = compose.onAllNodes(hasText(text)).fetchSemanticsNodes().size

    @Test
    fun followsTheAnimatorScaleAndReadsItAgainOnResume() {
        assertFalse(reduceMotion(compose.activity))
        var reduce: Boolean? = null
        compose.setContent { reduce = rememberReduceMotion() }
        compose.waitForIdle()
        assertEquals(false, reduce)

        animatorScale(0f)
        assertTrue(reduceMotion(compose.activity))
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(true, reduce)
    }

    @Test
    fun theThemeProvidesIt() {
        animatorScale(0f)
        var provided: Boolean? = null
        compose.setContent { MijoteTheme { provided = LocalReduceMotion.current } }
        compose.waitForIdle()
        assertEquals(true, provided)
    }

    @Test
    fun reducedMotionLeavesNothingRunning() {
        var count by mutableIntStateOf(1)
        var struck by mutableStateOf(false)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                Column {
                    SteamPot(Modifier.size(100.dp))
                    EmptyState(null, "empty")
                    TimerRing(0.5f, finished = false, modifier = Modifier.size(80.dp))
                    TimerRing(1f, finished = true, modifier = Modifier.size(80.dp))
                    AnimatedCount(count) { Text("n=$it") }
                    RollingText("1:0$count")
                    StrikeText(AnnotatedString("flour"), struck)
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        count = 2
        struck = true
        Snapshot.sendApplyNotifications()
        // One frame later the new values are there alone: no transition, nothing left to animate.
        compose.mainClock.advanceTimeByFrame()
        assertEquals(1, nodes("n=2"))
        assertEquals(0, nodes("n=1"))
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(1, nodes("1:02"))
    }

    @Test
    fun countersRollWhenMotionIsAllowed() {
        var count by mutableIntStateOf(1)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReduceMotion provides false) {
                AnimatedCount(count) { Text("n=$it") }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        count = 2
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeBy(50)
        // Mid-transition: the old value leaves while the new one comes in.
        assertEquals(1, nodes("n=1"))
        assertEquals(1, nodes("n=2"))
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(0, nodes("n=1"))
    }
}
