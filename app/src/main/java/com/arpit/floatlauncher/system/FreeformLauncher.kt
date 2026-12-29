package com.arpit.floatlauncher.system

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import com.arpit.floatlauncher.core.Anchor
import com.arpit.floatlauncher.core.AppEntry
import com.arpit.floatlauncher.core.LaunchAttempt
import com.arpit.floatlauncher.core.LaunchPlan
import com.arpit.floatlauncher.core.LaunchResult
import com.arpit.floatlauncher.core.Screen
import com.arpit.floatlauncher.core.SizePreset
import com.arpit.floatlauncher.core.WindowMath

/**
 * Opens an app in a floating window (bounds plus a forced freeform mode) or next to the
 * current app (split). Each way is tried in order; the first one that does not throw wins.
 * Whether Android really floats the window cannot be read from outside, so the result
 * says what was asked, not what happened.
 */
object FreeformLauncher {
    const val WINDOWING_MODE_FREEFORM = 5
    const val TEST_ACTIVITY = "com.arpit.floatlauncher.system.FreeformTestActivity"

    /** A window rectangle on screen, from the saved size and anchor settings. */
    fun boundsFor(
        ctx: Context,
        size: SizePreset,
        customWidthPct: Int,
        customHeightPct: Int,
        anchor: Anchor,
    ): Rect {
        val metrics = ctx.resources.displayMetrics
        val screen = Screen(metrics.widthPixels, metrics.heightPixels)
        val (cw, ch) = WindowMath.sizeFor(size, screen, customWidthPct, customHeightPct)
        val b = WindowMath.place(
            anchor,
            cw,
            ch,
            screen,
            WindowMath.dpToPx(WindowMath.MAXIMISE_MARGIN_DP, metrics.density),
            WindowMath.dpToPx(WindowMath.MIN_VISIBLE_DP, metrics.density),
        )
        return Rect(b.x, b.y, b.right, b.bottom)
    }

    fun launch(ctx: Context, app: AppEntry, bounds: Rect?, split: Boolean): LaunchResult {
        // Hidden-API access is only needed when a window is requested. Done once.
        if (bounds != null) HiddenApi.ensureExempt()
        for (attempt in LaunchPlan.attempts(split, bounds != null)) {
            val started = try {
                start(ctx, app, bounds, attempt)
                true
            } catch (t: Throwable) {
                false
            }
            if (started) return LaunchPlan.resultFor(attempt)
        }
        return LaunchPlan.failure(app.label)
    }

    private fun start(ctx: Context, app: AppEntry, bounds: Rect?, attempt: LaunchAttempt) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(app.packageName, app.activityName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        val options = ActivityOptions.makeBasic()
        when (attempt) {
            LaunchAttempt.FORCED_FREEFORM -> {
                options.setLaunchBounds(requireNotNull(bounds))
                // Throws when Android refuses the hidden method. The next attempt then runs.
                setLaunchWindowingMode(options, WINDOWING_MODE_FREEFORM)
            }
            LaunchAttempt.ADJACENT_FLAG -> {
                intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
                bounds?.let { options.setLaunchBounds(it) }
            }
            LaunchAttempt.PLAIN_WITH_BOUNDS -> bounds?.let { options.setLaunchBounds(it) }
        }
        ctx.startActivity(intent, options.toBundle())
    }

    private fun setLaunchWindowingMode(options: ActivityOptions, mode: Int) {
        val method = ActivityOptions::class.java.getMethod("setLaunchWindowingMode", Int::class.javaPrimitiveType)
        method.invoke(options, mode)
    }
}
