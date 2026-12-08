package com.karelisio.mijote.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/* Kitchen timers, as v1 (tag v1.2.0) `src/features/cooking/timers.ts`: a pure model over an injected clock. */

/**
 * A timer. Times are wall-clock milliseconds (`System.currentTimeMillis`): they survive the death
 * of the process and a reboot, and are what `AlarmManager.setAlarmClock` takes.
 */
@Serializable
data class CookTimer(
    val id: Int,
    /** What it times: "Étape 2 · 20 min". */
    val label: String,
    val recipeId: String? = null,
    val recipeTitle: String = "",
    /** Total length, grown by "+1 min". */
    val durationSec: Int,
    /** When it rings; null while paused and once done. */
    val endAt: Long? = null,
    /** Time left while paused. */
    val remainingMs: Long = 0,
    val done: Boolean = false,
) {
    val running: Boolean get() = endAt != null && !done
    val paused: Boolean get() = endAt == null && !done

    fun remainingMs(now: Long): Long = when {
        done -> 0
        endAt != null -> maxOf(0, endAt - now)
        else -> remainingMs
    }

    /** 0 when started, 1 when done. */
    fun progress(now: Long): Float =
        if (durationSec <= 0) 1f else (1f - remainingMs(now) / (durationSec * 1000f)).coerceIn(0f, 1f)
}

@Serializable
data class TimerState(val timers: List<CookTimer> = emptyList(), val nextId: Int = 1) {
    /** The new timer is the last one. */
    fun start(now: Long, label: String, recipeId: String?, recipeTitle: String, durationSec: Int): TimerState {
        val timer = CookTimer(nextId, label, recipeId, recipeTitle, durationSec, now + durationSec * 1000L, durationSec * 1000L)
        return TimerState(timers + timer, nextId + 1)
    }

    fun pause(id: Int, now: Long) = map(id) { if (it.running) it.copy(remainingMs = it.remainingMs(now), endAt = null) else it }

    fun resume(id: Int, now: Long) = map(id) { if (it.paused) it.copy(endAt = now + it.remainingMs) else it }

    /** Adds time to a running or paused timer; a done one starts again for [seconds]. */
    fun addTime(id: Int, seconds: Int, now: Long) = map(id) {
        val ms = seconds * 1000L
        when {
            it.done -> it.copy(done = false, durationSec = seconds, endAt = now + ms, remainingMs = ms)
            it.endAt != null -> it.copy(durationSec = it.durationSec + seconds, endAt = it.endAt + ms)
            else -> it.copy(durationSec = it.durationSec + seconds, remainingMs = it.remainingMs + ms)
        }
    }

    fun cancel(id: Int) = copy(timers = timers.filter { it.id != id })

    /** Running timers whose time is up become done; also returns them as they were (with their `endAt`). */
    fun finishDue(now: Long): Pair<TimerState, List<CookTimer>> {
        val due = timers.filter { it.running && it.endAt!! <= now }
        if (due.isEmpty()) return this to due
        val ids = due.map { it.id }.toSet()
        return copy(timers = timers.map { if (it.id in ids) it.copy(done = true, endAt = null, remainingMs = 0) else it }) to due
    }

    /** When the next running timer rings, or null. */
    fun nextEndAt(): Long? = timers.filter { it.running }.minOfOrNull { it.endAt!! }

    fun encode(): String = JSON.encodeToString(serializer(), this)

    private fun map(id: Int, transform: (CookTimer) -> CookTimer) = copy(timers = timers.map { if (it.id == id) transform(it) else it })

    companion object {
        private val JSON = Json { ignoreUnknownKeys = true }

        /** The saved state; an unreadable file gives no timers. */
        fun decode(text: String?): TimerState = try {
            if (text.isNullOrBlank()) TimerState() else JSON.decodeFromString(serializer(), text)
        } catch (_: Exception) {
            TimerState()
        }
    }
}

/** A timer found done later than this (phone off, process dead without its alarm) is not rung any more. */
const val LATE_RING_MS = 30 * 60_000L

/** Whether a timer that was due at [endAt] still rings at [now]. */
fun shouldRing(endAt: Long, now: Long): Boolean = now - endAt <= LATE_RING_MS
