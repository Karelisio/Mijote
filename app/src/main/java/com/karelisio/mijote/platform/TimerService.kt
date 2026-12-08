package com.karelisio.mijote.platform

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.karelisio.mijote.MijoteApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Foreground service (type `specialUse`: kitchen timers) that keeps the process alive while a
 * timer is active or ringing, and shows one notification per timer. It mirrors
 * [TimerController]; the alarms ([TimerAlarms]) ring even if it is killed.
 */
class TimerService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val timers by lazy { (application as MijoteApp).container.timers }
    private val notifications by lazy { TimerNotifications(this) }
    private var foregroundId = 0
    private var mirror: Job? = null
    private var tick: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (mirror == null) {
            running = true
            // Started with startForegroundService: startForeground is due whatever the state.
            showInForeground(TimerNotifications.PLACEHOLDER_ID, notifications.placeholder())
            mirror = scope.launch { combine(timers.state, timers.ringing) { _, _ -> }.collect { refresh() } }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        running = false
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun refresh() {
        val state = timers.state.value
        val ringing = timers.ringing.value
        val now = timers.now()
        val shown = state.timers.associate { TimerNotifications.idOf(it) to notifications.build(it, it.id in ringing, now) }
        val needed = TimerController.needsService(state, ringing)
        if (needed) {
            // The foreground notification: a ringing timer first, else the first active one.
            val first = state.timers.firstOrNull { it.id in ringing } ?: state.timers.first { !it.done }
            val id = TimerNotifications.idOf(first)
            if (foregroundId != id) showInForeground(id, shown.getValue(id))
        } else if (foregroundId != 0) {
            // Done timers keep their notification once the service is gone.
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
            foregroundId = 0
        }
        shown.forEach { (id, n) -> notifications.post(id, n) }
        (notifications.shownIds() - shown.keys).forEach(notifications::cancel)
        if (!needed) {
            notifications.cancel(TimerNotifications.PLACEHOLDER_ID)
            tick?.cancel()
            mirror?.cancel()
            mirror = null
            running = false
            stopSelf()
            return
        }
        scheduleTick(state.timers.filter { it.running }.minOfOrNull { (it.remainingMs(now) - 1).mod(60_000L) + 1 })
    }

    /** The minutes left and the progress bar are refreshed when a running timer crosses a minute. */
    private fun scheduleTick(inMs: Long?) {
        tick?.cancel()
        if (inMs == null) return
        tick = scope.launch {
            delay(inMs)
            refresh()
        }
    }

    private fun showInForeground(id: Int, notification: Notification) {
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        ServiceCompat.startForeground(this, id, notification, type)
        if (foregroundId != 0 && foregroundId != id) notifications.cancel(foregroundId)
        foregroundId = id
    }

    companion object {
        /** Whether the service exists in this process (it is not started again while it does). */
        @Volatile
        var running = false
            private set
    }
}
