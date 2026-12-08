package com.karelisio.mijote.platform

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.MijoteApp
import com.karelisio.mijote.domain.Recipe
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager

/** Reminder alarms: exact when allowed, scheduled again at boot, and the notification they post. */
@RunWith(RobolectricTestRunner::class)
class PrepReminderTest {
    private val app = ApplicationProvider.getApplicationContext<MijoteApp>()
    private val alarms get() = shadowOf(app.getSystemService(AlarmManager::class.java))
    private val plan get() = app.container.plan

    private fun waitFor(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "timeout" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
    }

    private fun mealWithReminder(at: Long): Long = runBlocking {
        app.container.database.dao().saveRecipe(Recipe("r1", "Bœuf bourguignon"))
        val meal = plan.add("2026-12-10", "dinner", "r1", "", 4)
        plan.setReminder(meal, at, "Sortir la viande du congélo")
        app.container.database.dao().reminderForMeal(meal)!!.id
    }

    @Test
    fun exactAlarmWhenAllowedElseInexact() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        val at = System.currentTimeMillis() + 3_600_000
        val id = mealWithReminder(at)
        val alarm = alarms.scheduledAlarms.single()
        assertEquals(at, alarm.triggerAtMs)
        assertTrue(alarm.isAllowWhileIdle)
        assertEquals(AlarmManager.RTC_WAKEUP, alarm.type)

        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        PrepReminderAlarms(app).schedule(id, at + 1)
        assertEquals(at + 1, alarms.scheduledAlarms.single().triggerAtMs)
    }

    @Test
    fun remindersAreScheduledAgainAtBoot() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        val at = System.currentTimeMillis() + 3_600_000
        val id = mealWithReminder(at)
        // A reboot clears the alarms.
        PrepReminderAlarms(app).cancel(id)
        assertTrue(alarms.scheduledAlarms.isEmpty())

        app.sendBroadcast(Intent(Intent.ACTION_BOOT_COMPLETED).setClass(app, TimerRestoreReceiver::class.java))
        waitFor { alarms.scheduledAlarms.isNotEmpty() }
        assertEquals(at, alarms.scheduledAlarms.single().triggerAtMs)
    }

    @Test
    fun alarmPostsTheNotificationOnceThenTheReminderIsDone() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val id = mealWithReminder(System.currentTimeMillis() + 60_000)
        val notifications = shadowOf(app.getSystemService(NotificationManager::class.java))

        app.sendBroadcast(
            Intent(PrepReminderAlarms.ACTION_REMINDER).setClass(app, PrepReminderReceiver::class.java)
                .putExtra(PrepReminderAlarms.EXTRA_REMINDER_ID, id),
        )
        waitFor { notifications.allNotifications.isNotEmpty() && runBlocking { plan.reminderWithMeal(id) } == null }
        val n = notifications.allNotifications.single()
        assertEquals("Sortir la viande du congélo", shadowOf(n).contentTitle)
        assertEquals("Bœuf bourguignon", shadowOf(n).contentText)
        assertEquals(PrepReminderNotifications.CHANNEL, n.channelId)
        assertNull(runBlocking { app.container.database.dao().reminder(id) })
    }
}
