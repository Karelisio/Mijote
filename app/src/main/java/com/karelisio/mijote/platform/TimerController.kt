package com.karelisio.mijote.platform

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.karelisio.mijote.data.TimerStore
import com.karelisio.mijote.domain.CookTimer
import com.karelisio.mijote.domain.TimerState
import com.karelisio.mijote.domain.shouldRing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * The app's timers (one instance, in [com.karelisio.mijote.AppContainer]): each change is saved,
 * the alarms follow the running timers, and [TimerService] is started while a timer is active or
 * ringing. Called on the main thread (UI, receivers, service).
 */
class TimerController(
    private val context: Context,
    private val store: TimerStore,
    /** Read when an alarm starts (the setting can change in between). */
    private val hapticsEnabled: suspend () -> Boolean,
    /** Main-thread scope of the process: the in-app end check and the ringing time limit. */
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val alarms = TimerAlarms(context)
    private val ringer = AlarmRinger(context)
    private val notifications by lazy { TimerNotifications(context) }

    private val _state = MutableStateFlow(store.load())
    val state: StateFlow<TimerState> = _state

    /** Done timers whose alarm is sounding. */
    private val _ringing = MutableStateFlow(emptySet<Int>())
    val ringing: StateFlow<Set<Int>> = _ringing

    private var dueCheck: Job? = null
    private var ringLimit: Job? = null

    fun now(): Long = clock()

    fun start(label: String, recipeId: String?, recipeTitle: String, seconds: Int): CookTimer {
        update { start(it, label, recipeId, recipeTitle, seconds) }
        return _state.value.timers.last()
    }

    fun pause(id: Int) = update { pause(id, it) }

    fun resume(id: Int) = update { resume(id, it) }

    fun addMinute(id: Int) {
        silence(id)
        update { addTime(id, 60, it) }
    }

    fun cancel(id: Int) {
        silence(id)
        update { cancel(id) }
    }

    /** "Stop" on the alarm screen: the timers that are ringing are closed. */
    fun stopRinging() = _ringing.value.forEach(::cancel)

    /**
     * At process start (launch, boot, alarm, notification action): alarms are scheduled again for
     * the running timers, those that ended meanwhile are finished, the service comes back.
     */
    fun restore() {
        _state.value.timers.filter { it.running }.forEach(alarms::schedule)
        finishDue()
        afterChange()
    }

    /** Running timers whose time is up become done and ring (an alarm went off, or the in-app check). */
    fun finishDue() {
        val now = clock()
        val (next, due) = _state.value.finishDue(now)
        if (due.isEmpty()) return
        commit(next)
        due.forEach { alarms.cancel(it.id) }
        val toRing = due.filter { shouldRing(it.endAt!!, now) }.map { it.id }
        if (toRing.isNotEmpty()) {
            _ringing.value += toRing
            ringLimit?.cancel()
            ringLimit = scope.launch {
                val vibrate = runCatching { hapticsEnabled() }.getOrDefault(true)
                // Not if stopped while the setting was read.
                if (_ringing.value.isNotEmpty()) ringer.start(vibrate)
                delay(MAX_RING_MS)
                silenceAll()
            }
        }
        afterChange()
    }

    /** The alarm stops (time limit): the done timers stay listed. */
    fun silenceAll() {
        _ringing.value = emptySet()
        stopRinger()
    }

    private fun silence(id: Int) {
        if (id !in _ringing.value) return
        _ringing.value -= id
        if (_ringing.value.isEmpty()) stopRinger()
    }

    private fun stopRinger() {
        ringLimit?.cancel()
        ringer.stop()
    }

    private fun update(transform: TimerState.(now: Long) -> TimerState) {
        val old = _state.value
        val new = old.transform(clock())
        if (new == old) return
        commit(new)
        // Alarms follow the timers whose end changed.
        for (t in old.timers) if (t.running && new.timers.none { it.id == t.id && it.endAt == t.endAt }) alarms.cancel(t.id)
        for (t in new.timers) if (t.running && old.timers.none { it.id == t.id && it.endAt == t.endAt }) alarms.schedule(t)
        // A closed timer's notification goes even when the service is not running.
        for (t in old.timers) if (new.timers.none { it.id == t.id }) notifications.cancel(TimerNotifications.idOf(t))
        afterChange()
    }

    private fun commit(state: TimerState) {
        _state.value = state
        try {
            store.save(state)
        } catch (e: Exception) {
            Log.e(TAG, "timers not saved", e)
        }
    }

    private fun afterChange() {
        if (needsService(_state.value, _ringing.value) && !TimerService.running) startService()
        dueCheck?.cancel()
        val next = _state.value.nextEndAt() ?: return
        dueCheck = scope.launch {
            delay(next - clock())
            finishDue()
        }
    }

    private fun startService() {
        try {
            ContextCompat.startForegroundService(context, Intent(context, TimerService::class.java))
        } catch (e: IllegalStateException) {
            // Not allowed from the background (Android 12+): the alarms still ring.
            Log.w(TAG, "timer service not started", e)
        }
    }

    companion object {
        private const val TAG = "Mijote"

        /** The alarm sounds for 2 minutes at most. */
        const val MAX_RING_MS = 2 * 60_000L

        /** The service runs while a timer counts (or is paused) or an alarm sounds. */
        fun needsService(state: TimerState, ringing: Set<Int>): Boolean = ringing.isNotEmpty() || state.timers.any { !it.done }
    }
}
