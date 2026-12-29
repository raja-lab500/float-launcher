package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchPlanTest {
    @Test fun splitUsesOnlyTheAdjacentAttempt() {
        assertEquals(listOf(LaunchAttempt.ADJACENT_FLAG), LaunchPlan.attempts(split = true, hasBounds = false))
        assertEquals(listOf(LaunchAttempt.ADJACENT_FLAG), LaunchPlan.attempts(split = true, hasBounds = true))
    }

    @Test fun windowTriesForcedFreeformFirst() =
        assertEquals(LaunchAttempt.FORCED_FREEFORM, LaunchPlan.attempts(split = false, hasBounds = true).first())

    @Test fun windowFallbackOrderIsForcedThenAdjacentThenPlain() =
        assertEquals(
            listOf(LaunchAttempt.FORCED_FREEFORM, LaunchAttempt.ADJACENT_FLAG, LaunchAttempt.PLAIN_WITH_BOUNDS),
            LaunchPlan.attempts(split = false, hasBounds = true),
        )

    @Test fun forcedFreeformIsNeverUsedForSplit() =
        assertFalse(LaunchPlan.attempts(split = true, hasBounds = true).contains(LaunchAttempt.FORCED_FREEFORM))

    @Test fun launchWithoutBoundsIsPlain() =
        assertEquals(listOf(LaunchAttempt.PLAIN_WITH_BOUNDS), LaunchPlan.attempts(split = false, hasBounds = false))

    @Test fun eachAttemptMapsToItsOwnResult() {
        assertEquals(LaunchResult.ForcedFreeform, LaunchPlan.resultFor(LaunchAttempt.FORCED_FREEFORM))
        assertEquals(LaunchResult.Adjacent, LaunchPlan.resultFor(LaunchAttempt.ADJACENT_FLAG))
        assertEquals(LaunchResult.BoundsOnly, LaunchPlan.resultFor(LaunchAttempt.PLAIN_WITH_BOUNDS))
        assertEquals(3, LaunchAttempt.values().map { LaunchPlan.resultFor(it) }.toSet().size)
    }

    @Test fun forcedFreeformMessageSaysAskedAndCannotCheck() {
        val msg = LaunchPlan.message(LaunchResult.ForcedFreeform, "Calendar")
        assertTrue(msg.contains("Asked Android for a floating window"))
        assertTrue(msg.contains("cannot check"))
        assertTrue(msg.contains("ADB steps in Setup"))
    }

    @Test fun boundsOnlyMessageDoesNotClaimFloating() {
        val msg = LaunchPlan.message(LaunchResult.BoundsOnly, "Calendar")
        assertFalse(msg.contains("floating"))
        assertTrue(msg.contains("may still have"))
    }

    @Test fun adjacentMessageSaysNextToCurrentApp() =
        assertTrue(LaunchPlan.message(LaunchResult.Adjacent, "Maps").contains("next to the current app"))

    @Test fun failedMessageIsTheReason() =
        assertEquals("No way", LaunchPlan.message(LaunchResult.Failed("No way"), "Maps"))

    @Test fun failureNamesTheApp() {
        val failed = LaunchPlan.failure("Notes")
        assertTrue(failed.reason.contains("Notes"))
        assertEquals(failed, LaunchPlan.message(failed, "Notes").let { LaunchResult.Failed(it) })
    }
}
