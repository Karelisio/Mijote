package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimersTest {
    private val t0 = 1_700_000_000_000L

    private fun started() = TimerState()
        .start(t0, "Étape 1 · 10 min", "r1", "Crêpes", 600)
        .start(t0 + 1_000, "Étape 3 · 30 s", "r1", "Crêpes", 30)

    @Test
    fun severalTimersRunAtOnce() {
        val s = started()
        assertEquals(listOf(1, 2), s.timers.map { it.id })
        assertEquals(3, s.nextId)
        val (a, b) = s.timers
        assertEquals("Étape 1 · 10 min", a.label)
        assertEquals("Crêpes", a.recipeTitle)
        assertEquals(t0 + 600_000, a.endAt)
        assertEquals(t0 + 31_000, b.endAt)
        assertEquals(540_000, a.remainingMs(t0 + 60_000))
        assertEquals(0.1f, a.progress(t0 + 60_000), 1e-4f)
        // The soonest end is the next alarm.
        assertEquals(t0 + 31_000, s.nextEndAt())
    }

    @Test
    fun pauseFreezesTheTimeLeftAndResumeStartsFromIt() {
        val paused = started().pause(1, t0 + 100_000)
        val a = paused.timers[0]
        assertTrue(a.paused)
        assertNull(a.endAt)
        assertEquals(500_000, a.remainingMs(t0 + 400_000))
        // The other timer goes on.
        assertTrue(paused.timers[1].running)
        assertEquals(t0 + 31_000, paused.nextEndAt())

        val resumed = paused.resume(1, t0 + 400_000).timers[0]
        assertTrue(resumed.running)
        assertEquals(t0 + 900_000, resumed.endAt)
        // Pausing twice or resuming a running timer changes nothing.
        assertEquals(paused, paused.pause(1, t0 + 200_000))
        assertEquals(started(), started().resume(1, t0 + 5_000))
    }

    @Test
    fun addMinuteToRunningPausedAndDoneTimers() {
        val s = started()
        val running = s.addTime(1, 60, t0 + 10_000).timers[0]
        assertEquals(t0 + 660_000, running.endAt)
        assertEquals(660, running.durationSec)

        val paused = s.pause(1, t0 + 100_000).addTime(1, 60, t0 + 200_000).timers[0]
        assertEquals(560_000, paused.remainingMs)
        assertEquals(660, paused.durationSec)

        // A done timer starts again for one minute.
        val (done, _) = s.finishDue(t0 + 40_000)
        val again = done.addTime(2, 60, t0 + 50_000).timers[1]
        assertFalse(again.done)
        assertEquals(t0 + 110_000, again.endAt)
        assertEquals(60, again.durationSec)
    }

    @Test
    fun cancelRemovesOnlyThatTimer() {
        val s = started().cancel(2)
        assertEquals(listOf(1), s.timers.map { it.id })
        // Ids are not reused.
        assertEquals(3, s.start(t0, "x", null, "", 10).timers.last().id)
    }

    @Test
    fun timersFinishWhenTheirTimeIsUp() {
        val s = started()
        val (same, none) = s.finishDue(t0 + 30_999)
        assertTrue(none.isEmpty())
        assertEquals(s, same)

        val (next, due) = s.finishDue(t0 + 31_000)
        assertEquals(listOf(2), due.map { it.id })
        // Returned as they were, with their end, to decide whether they still ring.
        assertEquals(t0 + 31_000, due[0].endAt)
        val b = next.timers[1]
        assertTrue(b.done)
        assertNull(b.endAt)
        assertEquals(0, b.remainingMs(t0 + 40_000))
        assertEquals(1f, b.progress(t0 + 40_000))
        assertEquals(t0 + 600_000, next.nextEndAt())
        // Paused timers never finish.
        assertTrue(s.pause(1, t0).finishDue(t0 + 10_000_000).second.none { it.id == 1 })
    }

    @Test
    fun stateSurvivesTheDeathOfTheProcess() {
        val s = started().pause(2, t0 + 11_000)
        val restored = TimerState.decode(s.encode())
        assertEquals(s, restored)
        // Restarted 20 minutes later: the running timer ended meanwhile, the paused one did not.
        val now = t0 + 20 * 60_000
        val (after, due) = restored.finishDue(now)
        assertEquals(listOf(1), due.map { it.id })
        assertTrue(after.timers[0].done)
        assertEquals(20_000, after.timers[1].remainingMs(now))
        assertTrue(shouldRing(due[0].endAt!!, now))
        // A timer found done long after its end (phone off) does not ring any more.
        assertFalse(shouldRing(t0, t0 + LATE_RING_MS + 1))
    }

    @Test
    fun unreadableStateGivesNoTimers() {
        assertEquals(TimerState(), TimerState.decode(null))
        assertEquals(TimerState(), TimerState.decode(""))
        assertEquals(TimerState(), TimerState.decode("{not json"))
        assertNull(TimerState().nextEndAt())
    }
}
