package com.karelisio.mijote.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.AlarmManagerCompat
import com.karelisio.mijote.MainActivity
import com.karelisio.mijote.domain.CookTimer

/**
 * One alarm per running timer, at its end: it rings even when the system (MagicOS & co.) has
 * killed the app and its service. Exact (`setAlarmClock`) when the user allows exact alarms,
 * otherwise `setAndAllowWhileIdle` (may be a few minutes late in Doze).
 */
class TimerAlarms(private val context: Context) {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    fun canScheduleExact(): Boolean = AlarmManagerCompat.canScheduleExactAlarms(alarms)

    fun schedule(timer: CookTimer) {
        val at = timer.endAt ?: return
        val operation = intent(timer.id)
        try {
            if (canScheduleExact()) {
                val show = PendingIntent.getActivity(
                    context,
                    timer.id,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                )
                AlarmManagerCompat.setAlarmClock(alarms, at, show, operation)
                return
            }
        } catch (_: SecurityException) {
            // Exact alarm access withdrawn in between: the inexact alarm below.
        }
        AlarmManagerCompat.setAndAllowWhileIdle(alarms, AlarmManager.RTC_WAKEUP, at, operation)
    }

    fun cancel(id: Int) = alarms.cancel(intent(id))

    private fun intent(id: Int): PendingIntent = PendingIntent.getBroadcast(
        context,
        id,
        Intent(context, TimerReceiver::class.java).setAction(TimerNotifications.ACTION_ALARM).putExtra(TimerNotifications.EXTRA_TIMER_ID, id),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}
