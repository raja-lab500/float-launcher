package com.arpit.floatlauncher.core

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** A window rectangle in screen pixels. */
data class Bounds(val x: Int, val y: Int, val w: Int, val h: Int) {
    val right: Int get() = x + w
    val bottom: Int get() = y + h
}

/** Usable screen size in pixels. */
data class Screen(val w: Int, val h: Int)

/** Window position and size as fractions of the screen, so it survives rotation. */
data class Fractions(val fx: Float, val fy: Float, val fw: Float, val fh: Float)

enum class SizePreset(val label: String, val widthPct: Int, val heightPct: Int) {
    SMALL("Small", 40, 50),
    MEDIUM("Medium", 60, 65),
    LARGE("Large", 80, 85),
    CUSTOM("Custom", 60, 60),
}

enum class Anchor { CENTRE, LEFT, RIGHT, TOP, BOTTOM }

object WindowMath {
    const val MIN_W_DP = 180
    const val MIN_H_DP = 140
    const val SNAP_DP = 16
    const val BUBBLE_DP = 56
    const val MAXIMISE_MARGIN_DP = 8
    const val MIN_VISIBLE_DP = 48
    const val KEYBOARD_TOP_FRACTION = 0.45f

    fun dpToPx(dp: Int, density: Float): Int = (dp * density).roundToInt()

    /** Window size for a preset, as a percentage of the screen. */
    fun sizeFor(preset: SizePreset, screen: Screen, customWidthPct: Int, customHeightPct: Int): Pair<Int, Int> {
        val wPct = if (preset == SizePreset.CUSTOM) customWidthPct else preset.widthPct
        val hPct = if (preset == SizePreset.CUSTOM) customHeightPct else preset.heightPct
        return Pair(screen.w * wPct / 100, screen.h * hPct / 100)
    }

    /** Places a window of size w x h against the chosen edge, then keeps it on screen. */
    fun place(anchor: Anchor, w: Int, h: Int, screen: Screen, marginPx: Int, minVisiblePx: Int): Bounds {
        val centreX = (screen.w - w) / 2
        val centreY = (screen.h - h) / 2
        val raw = when (anchor) {
            Anchor.CENTRE -> Bounds(centreX, centreY, w, h)
            Anchor.LEFT -> Bounds(marginPx, centreY, w, h)
            Anchor.RIGHT -> Bounds(screen.w - w - marginPx, centreY, w, h)
            Anchor.TOP -> Bounds(centreX, marginPx, w, h)
            Anchor.BOTTOM -> Bounds(centreX, screen.h - h - marginPx, w, h)
        }
        return clampPosition(raw, screen, minVisiblePx)
    }

    fun clampSize(w: Int, h: Int, screen: Screen, minW: Int, minH: Int): Pair<Int, Int> =
        Pair(w.coerceIn(minW, max(minW, screen.w)), h.coerceIn(minH, max(minH, screen.h)))

    /** Keeps at least minVisiblePx of the window on screen, with its title bar reachable. */
    fun clampPosition(b: Bounds, screen: Screen, minVisiblePx: Int): Bounds {
        val vw = min(minVisiblePx, min(b.w, screen.w)).coerceAtLeast(1)
        val vh = min(minVisiblePx, min(b.h, screen.h)).coerceAtLeast(1)
        val x = b.x.coerceIn(vw - b.w, screen.w - vw)
        val y = b.y.coerceIn(0, screen.h - vh)
        return b.copy(x = x, y = y)
    }

    /** Snaps to a screen edge when the window is within thresholdPx of it. */
    fun snap(b: Bounds, screen: Screen, thresholdPx: Int): Bounds {
        var x = b.x
        var y = b.y
        if (abs(b.x) <= thresholdPx) {
            x = 0
        } else if (abs(screen.w - b.right) <= thresholdPx) {
            x = screen.w - b.w
        }
        if (abs(b.y) <= thresholdPx) {
            y = 0
        } else if (abs(screen.h - b.bottom) <= thresholdPx) {
            y = screen.h - b.h
        }
        return b.copy(x = x, y = y)
    }

    /** Resizes by a delta, never below the minimum and never past the screen edge. */
    fun resize(b: Bounds, dw: Int, dh: Int, screen: Screen, minW: Int, minH: Int): Bounds {
        val maxW = max(minW, screen.w - b.x)
        val maxH = max(minH, screen.h - b.y)
        return b.copy(w = (b.w + dw).coerceIn(minW, maxW), h = (b.h + dh).coerceIn(minH, maxH))
    }

    fun maximised(screen: Screen, marginPx: Int): Bounds {
        val m = marginPx.coerceAtLeast(0).coerceAtMost(min(screen.w, screen.h) / 2)
        return Bounds(m, m, screen.w - 2 * m, screen.h - 2 * m)
    }

    /** Moves the window up so its bottom edge sits above the keyboard area. */
    fun keyboardAvoidY(y: Int, h: Int, screenH: Int): Int {
        val limit = (screenH * KEYBOARD_TOP_FRACTION).toInt()
        if (y + h <= limit) return y
        return max(0, limit - h)
    }

    fun toFractions(b: Bounds, screen: Screen): Fractions {
        val sw = max(1, screen.w).toFloat()
        val sh = max(1, screen.h).toFloat()
        return Fractions(b.x / sw, b.y / sh, b.w / sw, b.h / sh)
    }

    fun fromFractions(f: Fractions, screen: Screen): Bounds = Bounds(
        (f.fx * screen.w).roundToInt(),
        (f.fy * screen.h).roundToInt(),
        (f.fw * screen.w).roundToInt(),
        (f.fh * screen.h).roundToInt(),
    )
}
