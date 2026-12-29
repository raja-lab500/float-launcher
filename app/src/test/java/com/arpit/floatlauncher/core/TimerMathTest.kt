package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerMathTest {
    @Test fun zeroDurationIsNull() = assertNull(TimerMath.durationMs(0, 0, 0))
    @Test fun fiveMinutes() = assertEquals(300_000L, TimerMath.durationMs(0, 5, 0))
    @Test fun mixedDuration() = assertEquals(3_723_000L, TimerMath.durationMs(1, 2, 3))
    @Test fun hoursOutOfRangeIsNull() = assertNull(TimerMath.durationMs(100, 0, 0))
    @Test fun minutesOutOfRangeIsNull() = assertNull(TimerMath.durationMs(0, 60, 0))
    @Test fun negativeSecondsIsNull() = assertNull(TimerMath.durationMs(0, 0, -1))

    @Test fun countdownZero() = assertEquals("00:00", TimerMath.countdownText(0))
    @Test fun countdownRoundsUpPartialSecond() = assertEquals("00:01", TimerMath.countdownText(500))
    @Test fun countdownExactSecond() = assertEquals("00:01", TimerMath.countdownText(1000))
    @Test fun countdownJustOverSecond() = assertEquals("00:02", TimerMath.countdownText(1001))
    @Test fun countdownUnderAnHour() = assertEquals("00:59", TimerMath.countdownText(59_000))
    @Test fun countdownHourShowsHours() = assertEquals("1:00:00", TimerMath.countdownText(3_600_000))
    @Test fun countdownNegativeClampsToZero() = assertEquals("00:00", TimerMath.countdownText(-5))

    @Test fun stopwatchHundredths() = assertEquals("00:01.23", TimerMath.stopwatchText(1234))
    @Test fun stopwatchZero() = assertEquals("00:00.00", TimerMath.stopwatchText(0))
    @Test fun stopwatchHours() = assertEquals("1:02:03.45", TimerMath.stopwatchText(3_723_456))

    @Test fun countdownStartAndRemaining() {
        val c = Countdown.of(10_000).start(1_000)
        assertTrue(c.running)
        assertEquals(8_000L, c.remaining(3_000))
    }

    @Test fun countdownPauseKeepsRemaining() {
        val c = Countdown.of(10_000).start(1_000).pause(3_000)
        assertFalse(c.running)
        assertEquals(8_000L, c.remainingMs)
    }

    @Test fun countdownResetRestoresTotal() {
        val c = Countdown.of(10_000).start(0).pause(4_000).reset()
        assertEquals(10_000L, c.remainingMs)
        assertFalse(c.running)
    }

    @Test fun countdownNeverNegative() = assertEquals(0L, Countdown.of(10_000).start(0).remaining(20_000))

    @Test fun finishedCountdownDoesNotStart() {
        assertFalse(Countdown(5_000, 0).start(0).running)
    }

    @Test fun countdownIsFinishedAtZero() = assertTrue(Countdown.of(1_000).start(0).isFinished(1_000))

    @Test fun stopwatchElapsedWhileRunning() = assertEquals(500L, Stopwatch().start(0).elapsed(500))

    @Test fun stopwatchPauseFreezesTime() = assertEquals(500L, Stopwatch().start(0).pause(500).elapsed(9_999))

    @Test fun stopwatchLapsStoreRunningTotal() {
        val s = Stopwatch().start(0).lap(1_000).lap(2_500)
        assertEquals(listOf(1_000L, 2_500L), s.laps)
        assertEquals(listOf(1_000L, 1_500L), s.splits())
    }

    @Test fun stopwatchLapWhenStoppedIsIgnored() = assertEquals(0, Stopwatch().lap(10).laps.size)

    @Test fun stopwatchLapsAreCapped() {
        var s = Stopwatch().start(0)
        for (i in 1..120) s = s.lap(i.toLong())
        assertEquals(TimerMath.MAX_LAPS, s.laps.size)
    }

    @Test fun stopwatchResetClearsEverything() {
        assertEquals(Stopwatch(), Stopwatch().start(0).lap(5).pause(10).reset())
    }
}
