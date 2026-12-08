package com.karelisio.mijote.platform

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.AlarmManagerCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.karelisio.mijote.MainActivity
import com.karelisio.mijote.MijoteApp
import com.karelisio.mijote.R
import com.karelisio.mijote.data.ReminderAlarms
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Preparation reminder alarms: exact (`setExactAndAllowWhileIdle`) when exact alarms are allowed,
 * otherwise `setAndAllowWhileIdle` (may be a few minutes late in Doze).
 */
class PrepReminderAlarms(private val context: Context) : ReminderAlarms {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    override fun schedule(id: Long, at: Long) {
        val operation = intent(id)
        try {
            if (AlarmManagerCompat.canScheduleExactAlarms(alarms)) {
                AlarmManagerCompat.setExactAndAllowWhileIdle(alarms, AlarmManager.RTC_WAKEUP, at, operation)
                return
            }
        } catch (_: SecurityException) {
            // Exact alarm access withdrawn in between: the inexact alarm below.
        }
        AlarmManagerCompat.setAndAllowWhileIdle(alarms, AlarmManager.RTC_WAKEUP, at, operation)
    }

    override fun cancel(id: Long) = alarms.cancel(intent(id))

    private fun intent(id: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        id.toInt(),
        Intent(context, PrepReminderReceiver::class.java).setAction(ACTION_REMINDER).putExtra(EXTRA_REMINDER_ID, id),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        const val ACTION_REMINDER = "com.karelisio.mijote.PREP_REMINDER"
        const val EXTRA_REMINDER_ID = "reminderId"
    }
}

/** A reminder's alarm: its notification (tap → the recipe, or the planner for a free meal), then it is done. */
class PrepReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != PrepReminderAlarms.ACTION_REMINDER) return
        val id = intent.getLongExtra(PrepReminderAlarms.EXTRA_REMINDER_ID, -1)
        val app = context.applicationContext as MijoteApp
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val plan = app.container.plan
                val (reminder, meal) = plan.reminderWithMeal(id) ?: return@launch
                val title = meal.recipeId?.let { app.container.recipes.get(it)?.title } ?: meal.text
                PrepReminderNotifications(context).post(reminder.id, reminder.text, title, meal.recipeId)
                plan.reminderShown(reminder.id)
            } catch (e: Exception) {
                Log.e("Mijote", "reminder $id not shown", e)
            } finally {
                pending.finish()
            }
        }
    }
}

/** Reminders after a reboot or an update; called by [TimerRestoreReceiver]. */
internal fun restorePrepReminders(context: Context, pending: BroadcastReceiver.PendingResult) {
    val app = context.applicationContext as MijoteApp
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
            app.container.plan.rescheduleReminders()
        } catch (e: Exception) {
            Log.e("Mijote", "reminders not rescheduled", e)
        } finally {
            pending.finish()
        }
    }
}

class PrepReminderNotifications(private val context: Context) {
    private val manager = NotificationManagerCompat.from(context)

    init {
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.reminder_channel))
                .setDescription(context.getString(R.string.reminder_channel_description))
                .build(),
        )
    }

    fun post(id: Long, text: String, mealTitle: String, recipeId: String?) {
        if (!manager.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val link = recipeId?.let { "mijote://recipes/${Uri.encode(it)}" } ?: "mijote://planner"
        val open = PendingIntent.getActivity(
            context,
            id.toInt(),
            Intent(Intent.ACTION_VIEW, link.toUri(), context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(text)
            .setContentText(mealTitle)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(NOTIFICATION_BASE + id.toInt(), notification)
        } catch (_: SecurityException) {
            // Permission revoked meanwhile.
        }
    }

    companion object {
        const val CHANNEL = "prep_reminders"

        /** Below the timer notification ids. */
        private const val NOTIFICATION_BASE = 500_000
    }
}
