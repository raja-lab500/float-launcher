package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Test

class GeometryTest {
    private val screen = Screen(1000, 2000)

    @Test fun dpToPxRoundsWithDensity() {
        assertEquals(40, WindowMath.dpToPx(16, 2.5f))
    }

    @Test fun presetSizeIsPercentOfScreen() {
        assertEquals(Pair(600, 1300), WindowMath.sizeFor(SizePreset.MEDIUM, screen, 10, 10))
    }

    @Test fun customSizeUsesSliderValues() {
        assertEquals(Pair(500, 800), WindowMath.sizeFor(SizePreset.CUSTOM, screen, 50, 40))
    }

    @Test fun placeCentre() {
        assertEquals(Bounds(300, 800, 400, 400), WindowMath.place(Anchor.CENTRE, 400, 400, screen, 8, 48))
    }

    @Test fun placeLeft() {
        assertEquals(Bounds(8, 800, 400, 400), WindowMath.place(Anchor.LEFT, 400, 400, screen, 8, 48))
    }

    @Test fun placeRight() {
        assertEquals(Bounds(592, 800, 400, 400), WindowMath.place(Anchor.RIGHT, 400, 400, screen, 8, 48))
    }

    @Test fun placeTop() {
        assertEquals(Bounds(300, 8, 400, 400), WindowMath.place(Anchor.TOP, 400, 400, screen, 8, 48))
    }

    @Test fun placeBottom() {
        assertEquals(Bounds(300, 1592, 400, 400), WindowMath.place(Anchor.BOTTOM, 400, 400, screen, 8, 48))
    }

    @Test fun clampKeepsMinimumVisibleOnLeft() {
        assertEquals(Bounds(-352, 0, 400, 400), WindowMath.clampPosition(Bounds(-1000, 0, 400, 400), screen, 48))
    }

    @Test fun clampKeepsTitleBarReachableOnBottomRight() {
        assertEquals(Bounds(952, 1952, 400, 400), WindowMath.clampPosition(Bounds(5000, 1990, 400, 400), screen, 48))
    }

    @Test fun snapsToLeftEdge() {
        assertEquals(Bounds(0, 500, 300, 300), WindowMath.snap(Bounds(10, 500, 300, 300), screen, 16))
    }

    @Test fun snapsToRightEdge() {
        assertEquals(Bounds(700, 500, 300, 300), WindowMath.snap(Bounds(690, 500, 300, 300), screen, 16))
    }

    @Test fun snapsToTopEdge() {
        assertEquals(Bounds(100, 0, 300, 300), WindowMath.snap(Bounds(100, 5, 300, 300), screen, 16))
    }

    @Test fun snapsToBottomEdge() {
        assertEquals(Bounds(100, 1700, 300, 300), WindowMath.snap(Bounds(100, 1690, 300, 300), screen, 16))
    }

    @Test fun noSnapWhenFarFromEdges() {
        assertEquals(Bounds(100, 100, 300, 300), WindowMath.snap(Bounds(100, 100, 300, 300), screen, 16))
    }

    @Test fun resizeStopsAtMinimum() {
        assertEquals(Bounds(0, 0, 180, 140), WindowMath.resize(Bounds(0, 0, 300, 300), -500, -500, screen, 180, 140))
    }

    @Test fun resizeStopsAtScreenEdge() {
        assertEquals(200, WindowMath.resize(Bounds(800, 0, 100, 100), 500, 0, screen, 180, 140).w)
    }

    @Test fun maximisedUsesMargin() {
        assertEquals(Bounds(8, 8, 984, 1984), WindowMath.maximised(screen, 8))
    }

    @Test fun keyboardMovesWindowUp() {
        assertEquals(500, WindowMath.keyboardAvoidY(1000, 400, 2000))
    }

    @Test fun keyboardLeavesHighWindowAlone() {
        assertEquals(100, WindowMath.keyboardAvoidY(100, 400, 2000))
    }

    @Test fun keyboardNeverGoesAboveScreen() {
        assertEquals(0, WindowMath.keyboardAvoidY(0, 1000, 2000))
    }

    @Test fun fractionsRoundTrip() {
        val b = Bounds(100, 200, 300, 400)
        val f = WindowMath.toFractions(b, screen)
        assertEquals(0.1f, f.fx, 1e-6f)
        assertEquals(0.3f, f.fw, 1e-6f)
        assertEquals(b, WindowMath.fromFractions(f, screen))
    }

    @Test fun clampSizeRespectsMinimumAndScreen() {
        assertEquals(Pair(180, 2000), WindowMath.clampSize(50, 9000, screen, 180, 140))
    }

    @Test fun boundsEdges() {
        val b = Bounds(10, 20, 30, 40)
        assertEquals(40, b.right)
        assertEquals(60, b.bottom)
    }
}
