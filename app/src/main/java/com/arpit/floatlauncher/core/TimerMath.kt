package com.arpit.floatlauncher.core

import java.util.Locale
import kotlin.math.max

object TimerMath {
    const val MAX_HOURS = 99
    const val MAX_LAPS = 99

    /** Returns null when the time is out of range or zero. */
    fun durationMs(hours: Int, minutes: Int, seconds: Int): Long? {
        if (hours !in 0..MAX_HOURS || minutes !in 0..59 || seconds !in 0..59) return null
        val total = hours * 3600L + minutes * 60L + seconds
        return if (total == 0L) null else total * 1000L
    }

    /** Countdown text. Partial seconds round up, so 0.5 s left still shows 00:01. */
    fun countdownText(ms: Long): String {
        val totalSeconds = (max(0L, ms) + 999L) / 1000L
        return clock(totalSeconds)
    }

    /** Stopwatch text with hundredths. */
    fun stopwatchText(ms: Long): String {
        val safe = max(0L, ms)
        val hundredths = (safe % 1000L) / 10L
        return clock(safe / 1000L) + String.format(Locale.US, ".%02d", hundredths)
    }

    private fun clock(totalSeconds: Long): String {
        val h = totalSeconds / 3600L
        val m = (totalSeconds % 3600L) / 60L
        val s = totalSeconds % 60L
        return if (h > 0) {
            String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        } else {
            String.format(Locale.US, "%02d:%02d", m, s)
        }
    }
}

/** A countdown. runningSince is the elapsed-realtime clock value when it last started. */
data class Countdown(val totalMs: Long, val remainingMs: Long, val runningSince: Long? = null) {
    val running: Boolean get() = runningSince != null

    fun remaining(now: Long): Long {
        val since = runningSince ?: return remainingMs
        return max(0L, remainingMs - (now - since))
    }

    fun start(now: Long): Countdown =
        if (runningSince != null || remainingMs <= 0L) this else copy(runningSince = now)

    fun pause(now: Long): Countdown =
        if (runningSince == null) this else copy(remainingMs = remaining(now), runningSince = null)

    fun reset(): Countdown = copy(remainingMs = totalMs, runningSince = null)

    fun isFinished(now: Long): Boolean = remaining(now) <= 0L

    companion object {
        fun of(ms: Long): Countdown = Countdown(ms, ms)
    }
}

/** A stopwatch with laps. Laps store the elapsed time at each lap press. */
data class Stopwatch(
    val accumulatedMs: Long = 0L,
    val runningSince: Long? = null,
    val laps: List<Long> = emptyList(),
) {
    fun elapsed(now: Long): Long {
        val since = runningSince ?: return accumulatedMs
        return accumulatedMs + max(0L, now - since)
    }

    fun start(now: Long): Stopwatch = if (runningSince != null) this else copy(runningSince = now)

    fun pause(now: Long): Stopwatch =
        if (runningSince == null) this else copy(accumulatedMs = elapsed(now), runningSince = null)

    fun lap(now: Long): Stopwatch =
        if (runningSince == null) this else copy(laps = (laps + elapsed(now)).takeLast(TimerMath.MAX_LAPS))

    fun reset(): Stopwatch = Stopwatch()

    /** Time taken for each lap, not the running total. */
    fun splits(): List<Long> = laps.mapIndexed { i, v -> if (i == 0) v else v - laps[i - 1] }
}
