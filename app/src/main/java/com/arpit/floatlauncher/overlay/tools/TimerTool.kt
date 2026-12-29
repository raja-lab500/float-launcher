package com.arpit.floatlauncher.overlay.tools

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arpit.floatlauncher.core.Countdown
import com.arpit.floatlauncher.core.Stopwatch
import com.arpit.floatlauncher.core.TimerMath
import com.arpit.floatlauncher.overlay.Alerts
import kotlinx.coroutines.delay

private val PRESET_MINUTES = listOf(1, 5, 10, 25)

@Composable
fun TimerTool(haptics: Boolean) {
    val ctx = LocalContext.current
    var stopwatchMode by rememberSaveable { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(Countdown.of(5 * 60_000L)) }
    var stopwatch by remember { mutableStateOf(Stopwatch()) }
    var nowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }

    val running = if (stopwatchMode) stopwatch.runningSince != null else countdown.running

    // Ticks while something runs. A countdown that reaches zero pauses and alerts once.
    LaunchedEffect(running, stopwatchMode) {
        while (running) {
            nowMs = SystemClock.elapsedRealtime()
            val c = countdown
            if (!stopwatchMode && c.running && c.isFinished(nowMs)) {
                countdown = c.pause(nowMs)
                Alerts.timerDone(ctx, haptics)
                break
            }
            delay(100)
        }
        nowMs = SystemClock.elapsedRealtime()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilledTonalButton(onClick = { stopwatchMode = false }, enabled = stopwatchMode) {
                Text("Timer", fontSize = 13.sp)
            }
            FilledTonalButton(onClick = { stopwatchMode = true }, enabled = !stopwatchMode) {
                Text("Stopwatch", fontSize = 13.sp)
            }
        }

        if (!stopwatchMode) {
            Text(
                text = TimerMath.countdownText(countdown.remaining(nowMs)),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PRESET_MINUTES.forEach { minutes ->
                    TextButton(
                        onClick = {
                            countdown = Countdown.of(minutes * 60_000L)
                            nowMs = SystemClock.elapsedRealtime()
                        },
                        enabled = !countdown.running,
                    ) {
                        Text("${minutes}m", fontSize = 12.sp)
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilledTonalButton(onClick = {
                    val now = SystemClock.elapsedRealtime()
                    countdown = if (countdown.running) countdown.pause(now) else countdown.start(now)
                    nowMs = now
                }) {
                    Text(if (countdown.running) "Pause" else "Start", fontSize = 13.sp)
                }
                TextButton(onClick = {
                    countdown = countdown.reset()
                    nowMs = SystemClock.elapsedRealtime()
                }) {
                    Text("Reset", fontSize = 13.sp)
                }
            }
        } else {
            Text(
                text = TimerMath.stopwatchText(stopwatch.elapsed(nowMs)),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilledTonalButton(onClick = {
                    val now = SystemClock.elapsedRealtime()
                    stopwatch = if (stopwatch.runningSince != null) stopwatch.pause(now) else stopwatch.start(now)
                    nowMs = now
                }) {
                    Text(if (stopwatch.runningSince != null) "Pause" else "Start", fontSize = 13.sp)
                }
                TextButton(
                    onClick = {
                        val now = SystemClock.elapsedRealtime()
                        stopwatch = stopwatch.lap(now)
                        nowMs = now
                    },
                    enabled = stopwatch.runningSince != null,
                ) {
                    Text("Lap", fontSize = 13.sp)
                }
                TextButton(onClick = {
                    stopwatch = stopwatch.reset()
                    nowMs = SystemClock.elapsedRealtime()
                }) {
                    Text("Reset", fontSize = 13.sp)
                }
            }
            val splits = stopwatch.splits()
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                splits.asReversed().take(5).forEachIndexed { i, ms ->
                    val number = splits.size - i
                    Text(
                        text = "Lap $number   ${TimerMath.stopwatchText(ms)}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
