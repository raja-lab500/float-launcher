package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ToolsTest {
    @Test fun fromNameFindsTool() = assertEquals(ToolKind.CALCULATOR, ToolKind.fromName("CALCULATOR"))
    @Test fun fromNameNullIsNull() = assertNull(ToolKind.fromName(null))
    @Test fun fromNameUnknownIsNull() = assertNull(ToolKind.fromName("nope"))
    @Test fun timerLabel() = assertEquals("Timer & stopwatch", ToolKind.TIMER.label)

    @Test fun newToolOpens() = assertEquals(OpenDecision.Open, ToolWindows.decide(emptySet(), ToolKind.NOTES))

    @Test fun openToolComesToFront() =
        assertEquals(OpenDecision.BringToFront, ToolWindows.decide(setOf(ToolKind.NOTES), ToolKind.NOTES))

    @Test fun openToolWinsOverCap() =
        assertEquals(OpenDecision.BringToFront, ToolWindows.decide(ToolKind.values().toSet(), ToolKind.TIMER))

    @Test fun capIsFourWindows() = assertEquals(4, ToolWindows.MAX_WINDOWS)
}
