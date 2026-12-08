package com.karelisio.mijote.platform

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import com.karelisio.mijote.MainActivity
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.CookTimer
import com.karelisio.mijote.domain.formatClock

/**
 * Timer notifications: one per timer, a countdown while it runs (a promoted Live Update with a
 * progress bar on Android 16+, a counting-down chronometer before) and a high-priority alarm once
 * it is done.
 */
class TimerNotifications(private val context: Context) {
    private val manager = NotificationManagerCompat.from(context)

    init {
        manager.createNotificationChannelsCompat(
            listOf(
                NotificationChannelCompat.Builder(CHANNEL_COUNTDOWN, NotificationManagerCompat.IMPORTANCE_LOW)
                    .setName(context.getString(R.string.timers_channel))
                    .setDescription(context.getString(R.string.timers_channel_description))
                    .setShowBadge(false)
                    .build(),
                // Silent: the alarm sound and vibration are played by AlarmRinger (looping, alarm stream).
                NotificationChannelCompat.Builder(CHANNEL_ALARM, NotificationManagerCompat.IMPORTANCE_HIGH)
                    .setName(context.getString(R.string.timers_alarm_channel))
                    .setDescription(context.getString(R.string.timers_alarm_channel_description))
                    .setSound(null, null)
                    .setVibrationEnabled(false)
                    .build(),
            ),
        )
    }

    fun canPost(): Boolean = manager.areNotificationsEnabled() &&
        (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)

    /** Ids of the timer notifications currently shown. */
    fun shownIds(): Set<Int> = manager.activeNotifications.map { it.id }.filter { it >= ID_BASE }.toSet()

    fun post(id: Int, notification: Notification) {
        if (!canPost()) return
        try {
            manager.notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked meanwhile.
        }
    }

    fun cancel(id: Int) = manager.cancel(id)

    fun build(timer: CookTimer, ringing: Boolean, now: Long): Notification =
        if (timer.done) alarm(timer, ringing) else countdown(timer, now)

    /** Shown while the service starts with no timer to show (it stops right away). */
    fun placeholder(): Notification = NotificationCompat.Builder(context, CHANNEL_COUNTDOWN)
        .setSmallIcon(R.drawable.ic_stat_timer)
        .setContentTitle(context.getString(R.string.cooking_timers))
        .setSilent(true)
        .build()

    private fun countdown(timer: CookTimer, now: Long): Notification {
        val remaining = timer.remainingMs(now)
        val builder = NotificationCompat.Builder(context, CHANNEL_COUNTDOWN)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentTitle(timer.recipeTitle.ifEmpty { timer.label })
            .setContentText(
                if (timer.running) timer.label else context.getString(R.string.timers_paused, timer.label, formatClock(remaining / 1000.0)),
            )
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(openCooking(timer))
            // Android 16 Live Update: kept in the status bar chip and readable by other apps.
            .setRequestPromotedOngoing(true)
            .setShortCriticalText(shortRemaining(timer, remaining))
        if (timer.running) {
            builder.setWhen(timer.endAt!!).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
        } else {
            builder.setShowWhen(false)
        }
        if (Build.VERSION.SDK_INT >= 36) {
            val total = timer.durationSec.coerceAtLeast(1)
            builder.setStyle(
                NotificationCompat.ProgressStyle()
                    .setProgressSegments(listOf(NotificationCompat.ProgressStyle.Segment(total)))
                    .setProgress((total - remaining / 1000).toInt().coerceIn(0, total))
                    .setStyledByProgress(true)
                    .setProgressTrackerIcon(IconCompat.createWithResource(context, R.drawable.ic_stat_timer)),
            )
        }
        if (timer.running) {
            builder.addAction(R.drawable.ic_pause, context.getString(R.string.cooking_pause), action(ACTION_PAUSE, timer.id))
        } else {
            builder.addAction(R.drawable.ic_play_arrow, context.getString(R.string.cooking_resume), action(ACTION_RESUME, timer.id))
        }
        return builder
            .addAction(R.drawable.ic_add, context.getString(R.string.timers_plus_one), action(ACTION_ADD_MINUTE, timer.id))
            .addAction(R.drawable.ic_stop, context.getString(R.string.timers_stop), action(ACTION_STOP, timer.id))
            .build()
    }

    private fun alarm(timer: CookTimer, ringing: Boolean): Notification {
        val body = context.getString(R.string.cooking_timer_done_body, timer.label) +
            (if (timer.recipeTitle.isNotEmpty()) " · ${timer.recipeTitle}" else "")
        val builder = NotificationCompat.Builder(context, CHANNEL_ALARM)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentTitle(context.getString(R.string.cooking_timer_done))
            .setContentText(body)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(ringing)
            .setContentIntent(openCooking(timer))
            // Swiping the alarm away closes the timer.
            .setDeleteIntent(action(ACTION_STOP, timer.id))
            .addAction(R.drawable.ic_stop, context.getString(R.string.timers_stop), action(ACTION_STOP, timer.id))
        if (ringing) {
            // Full screen over the lock screen when allowed, else a heads-up notification.
            val fullScreen = PendingIntent.getActivity(
                context,
                timer.id,
                Intent(context, AlarmActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            if (manager.canUseFullScreenIntent()) builder.setFullScreenIntent(fullScreen, true)
        }
        return builder.build()
    }

    /** "12 min", "<1 min" while running (refreshed every minute), the clock while paused. */
    private fun shortRemaining(timer: CookTimer, remaining: Long): String = when {
        !timer.running -> formatClock(remaining / 1000.0)
        remaining < 60_000 -> context.getString(R.string.timers_less_than_a_minute)
        else -> context.getString(R.string.timers_minutes_left, ((remaining + 59_999) / 60_000).toInt())
    }

    /** The recipe's cooking mode (mijote://recipes/<id>/cook), or the app. */
    private fun openCooking(timer: CookTimer): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        timer.recipeId?.let { intent.setAction(Intent.ACTION_VIEW).setData("mijote://recipes/${Uri.encode(it)}/cook".toUri()) }
        return PendingIntent.getActivity(context, timer.id, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun action(action: String, timerId: Int): PendingIntent = PendingIntent.getBroadcast(
        context,
        timerId,
        Intent(context, TimerReceiver::class.java).setAction(action).putExtra(EXTRA_TIMER_ID, timerId),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        const val CHANNEL_COUNTDOWN = "timers"
        const val CHANNEL_ALARM = "timer_alarm"

        /** Notification id of a timer: [ID_BASE] + its id. */
        const val ID_BASE = 1000
        const val PLACEHOLDER_ID = ID_BASE - 1

        const val ACTION_ALARM = "com.karelisio.mijote.timer.ALARM"
        const val ACTION_PAUSE = "com.karelisio.mijote.timer.PAUSE"
        const val ACTION_RESUME = "com.karelisio.mijote.timer.RESUME"
        const val ACTION_ADD_MINUTE = "com.karelisio.mijote.timer.ADD_MINUTE"
        const val ACTION_STOP = "com.karelisio.mijote.timer.STOP"
        const val EXTRA_TIMER_ID = "timerId"

        fun idOf(timer: CookTimer) = ID_BASE + timer.id
    }
}
