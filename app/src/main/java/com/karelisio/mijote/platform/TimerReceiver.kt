package com.karelisio.mijote.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.karelisio.mijote.MijoteApp

/** A timer's alarm going off, and the actions of its notification (Pause, Resume, +1 min, Stop). */
class TimerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val timers = (context.applicationContext as MijoteApp).container.timers
        val id = intent.getIntExtra(TimerNotifications.EXTRA_TIMER_ID, -1)
        when (intent.action) {
            TimerNotifications.ACTION_ALARM -> timers.finishDue()
            TimerNotifications.ACTION_PAUSE -> timers.pause(id)
            TimerNotifications.ACTION_RESUME -> timers.resume(id)
            TimerNotifications.ACTION_ADD_MINUTE -> timers.addMinute(id)
            TimerNotifications.ACTION_STOP -> timers.cancel(id)
        }
    }
}

/** After a reboot (alarms are cleared) or an app update: timer and reminder alarms are scheduled again. */
class TimerRestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            (context.applicationContext as MijoteApp).container.timers.restore()
            restorePrepReminders(context, goAsync())
        }
    }
}
