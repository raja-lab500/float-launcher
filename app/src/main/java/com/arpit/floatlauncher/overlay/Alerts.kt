package com.arpit.floatlauncher.overlay

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Vibrator
import android.os.VibrationEffect
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object Alerts {
    const val CHANNEL_TOOLS = "floating_tools"
    const val CHANNEL_TIMER = "timer_done"
    private const val NOTIFY_TIMER_ID = 42

    fun ensureChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_TOOLS, "Floating tools", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Shown while floating tool windows are open"
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_TIMER, "Timer finished", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Shown when a countdown ends"
            },
        )
    }

    /** Short tick for button presses. */
    fun tap(ctx: Context, enabled: Boolean) {
        if (enabled) vibrate(ctx, longArrayOf(0L, 12L))
    }

    fun timerDone(ctx: Context, haptics: Boolean) {
        if (haptics) vibrate(ctx, longArrayOf(0L, 400L, 200L, 400L))
        postTimerNotification(ctx)
    }

    @SuppressLint("MissingPermission")
    private fun postTimerNotification(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val n = NotificationCompat.Builder(ctx, CHANNEL_TIMER)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Timer finished")
            .setContentText("Your countdown has ended.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(ctx).notify(NOTIFY_TIMER_ID, n)
    }

    private fun vibrate(ctx: Context, pattern: LongArray) {
        try {
            val v = ctx.getSystemService(Vibrator::class.java) ?: return
            if (!v.hasVibrator()) return
            v.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } catch (e: Exception) {
            // No vibration on this phone. The app still works.
        }
    }
}
