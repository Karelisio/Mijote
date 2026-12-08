package com.karelisio.mijote.platform

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.MijoteApp
import com.karelisio.mijote.R
import com.karelisio.mijote.data.TimerStore
import com.karelisio.mijote.domain.TimerState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController
import org.robolectric.shadows.ShadowAlarmManager
import java.io.File

/** Alarms scheduled again when the process starts, the alarm going off, and the foreground service. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class TimerServiceTest {
    private val app = ApplicationProvider.getApplicationContext<MijoteApp>()
    private val alarms get() = shadowOf(app.getSystemService(AlarmManager::class.java))
    private val notifications get() = shadowOf(app.getSystemService(NotificationManager::class.java))
    private val store = TimerStore(File(app.filesDir, "test-timers.json"))
    private val scope = TestScope()
    private var now = 1_700_000_000_000L
    private var service: ServiceController<TimerService>? = null

    private fun controller() = TimerController(app, store, { false }, scope, { now })

    @Before
    fun grantNotifications() = shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

    @After
    fun stopService() {
        service?.destroy()
        ShadowAlarmManager.reset()
    }

    @Test
    fun alarmsAreScheduledAgainWhenTheProcessStarts() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        store.save(
            TimerState()
                .start(now, "Étape 1 · 10 min", "r1", "Crêpes", 600)
                .start(now, "Étape 2 · 5 min", "r1", "Crêpes", 300)
                .pause(2, now + 1_000),
        )

        // A new process, 1 minute later.
        now += 60_000
        controller().restore()

        val scheduled = alarms.scheduledAlarms
        assertEquals(1, scheduled.size)
        assertEquals(1_700_000_600_000L, scheduled[0].triggerAtMs)
        // Exact: an alarm clock.
        assertNotNull(scheduled[0].alarmClockInfo)
    }

    @Test
    fun withoutExactAlarmsTheAlarmIsInexactButWakesTheDevice() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        val timers = controller()
        timers.start("Étape 1 · 10 min", "r1", "Crêpes", 600)

        val alarm = alarms.scheduledAlarms.single()
        assertNull(alarm.alarmClockInfo)
        assertTrue(alarm.isAllowWhileIdle)
        assertEquals(AlarmManager.RTC_WAKEUP, alarm.getType())
        assertEquals(now + 600_000, alarm.triggerAtMs)
    }

    @Test
    fun alarmsFollowPauseResumeAddAndCancel() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        val timers = controller()
        val t = timers.start("Étape 1 · 10 min", "r1", "Crêpes", 600)
        timers.pause(t.id)
        assertTrue(alarms.scheduledAlarms.isEmpty())
        now += 5_000
        timers.resume(t.id)
        assertEquals(now + 600_000, alarms.scheduledAlarms.single().triggerAtMs)
        timers.addMinute(t.id)
        assertEquals(now + 660_000, alarms.scheduledAlarms.single().triggerAtMs)
        timers.cancel(t.id)
        assertTrue(alarms.scheduledAlarms.isEmpty())
        // Saved at each change.
        assertEquals(TimerState(nextId = 2), store.load())
    }

    @Test
    fun timerEndedWhileTheProcessWasDeadIsDoneAndRingsAtRestart() {
        store.save(TimerState().start(now, "Étape 1 · 1 min", "r1", "Crêpes", 60))
        now += 90_000
        val timers = controller()
        timers.restore()
        assertTrue(timers.state.value.timers.single().done)
        assertEquals(setOf(1), timers.ringing.value)
        assertTrue(alarms.scheduledAlarms.isEmpty())
        // "Stop": the rung timer is closed and the alarm stops.
        timers.stopRinging()
        assertTrue(timers.state.value.timers.isEmpty())
        assertTrue(timers.ringing.value.isEmpty())
    }

    @Test
    fun alarmGoingOffFinishesTheTimerAndRingsUntilTheTimeLimit() {
        val timers = controller()
        timers.start("Étape 1 · 1 min", "r1", "Crêpes", 60)
        now += 60_000
        timers.finishDue()
        assertEquals(setOf(1), timers.ringing.value)
        scope.runCurrent()
        scope.testScheduler.advanceTimeBy(TimerController.MAX_RING_MS + 1)
        scope.runCurrent()
        // Silent after 2 minutes, but still listed as done.
        assertTrue(timers.ringing.value.isEmpty())
        assertTrue(timers.state.value.timers.single().done)
    }

    @Test
    fun startingATimerStartsTheForegroundServiceWhichStopsWithTheLastTimer() {
        val timers = app.container.timers
        val timer = timers.start("Étape 2 · 10 min", "r1", "Crêpes", 600)

        val intent = shadowOf(app).nextStartedService
        assertEquals(TimerService::class.java.name, intent.component!!.className)
        service = Robolectric.buildService(TimerService::class.java, intent).create().startCommand(0, 1)
        shadowOf(Looper.getMainLooper()).idle()
        val shadow = shadowOf(service!!.get())
        assertTrue(TimerService.running)

        // Its foreground notification is the timer's countdown, with its actions.
        val id = TimerNotifications.ID_BASE + timer.id
        assertEquals(id, shadow.lastForegroundNotificationId)
        val n = notifications.getNotification(id)
        assertEquals("Crêpes", n.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("Étape 2 · 10 min", n.extras.getCharSequence(Notification.EXTRA_TEXT).toString())
        assertEquals(timer.endAt, n.`when`)
        assertTrue(n.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER))
        assertTrue(n.extras.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN))
        assertTrue(n.flags and Notification.FLAG_ONGOING_EVENT != 0)
        // Android 16+ Live Update: promoted progress notification, minutes left in the status bar chip.
        if (Build.VERSION.SDK_INT >= 36) {
            assertEquals(Notification.ProgressStyle::class.java.name, n.extras.getString(Notification.EXTRA_TEMPLATE))
            assertTrue(n.extras.getBoolean(Notification.EXTRA_REQUEST_PROMOTED_ONGOING))
            assertEquals("10 min", n.shortCriticalText)
        }
        assertEquals(listOf(R.string.cooking_pause, R.string.timers_plus_one, R.string.timers_stop).map(app::getString), n.actions.map { it.title.toString() })

        // Paused: the notification says so and offers Resume.
        timers.pause(timer.id)
        shadowOf(Looper.getMainLooper()).idle()
        val paused = notifications.getNotification(id)
        assertFalse(paused.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER))
        assertEquals(app.getString(R.string.cooking_resume), paused.actions[0].title.toString())

        // A second timer: a second notification.
        val second = timers.start("Minuteur", "r1", "Crêpes", 300)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(2, notifications.allNotifications.size)

        timers.cancel(timer.id)
        timers.cancel(second.id)
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(shadow.isStoppedBySelf)
        assertFalse(TimerService.running)
        assertTrue(notifications.allNotifications.isEmpty())
    }

    @Test
    fun notificationActionsDriveTheTimers() {
        val timers = app.container.timers
        val t = timers.start("Étape 1 · 10 min", "r1", "Crêpes", 600)
        fun send(action: String) = TimerReceiver().onReceive(
            app,
            Intent(app, TimerReceiver::class.java).setAction(action).putExtra(TimerNotifications.EXTRA_TIMER_ID, t.id),
        )
        send(TimerNotifications.ACTION_PAUSE)
        assertTrue(timers.state.value.timers.single().paused)
        send(TimerNotifications.ACTION_RESUME)
        assertTrue(timers.state.value.timers.single().running)
        send(TimerNotifications.ACTION_ADD_MINUTE)
        assertEquals(660, timers.state.value.timers.single().durationSec)
        send(TimerNotifications.ACTION_STOP)
        assertTrue(timers.state.value.timers.isEmpty())
    }
}
