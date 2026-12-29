package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitMessagesTest {
    @Test fun rejectedCommandAsksToOpenAnAppFirst() =
        assertEquals(
            "Android did not accept the split command. Open an app first, then tap Split.",
            SplitMessages.forResult(connected = true, accepted = false),
        )

    @Test fun helperOffSaysHelperIsOff() =
        assertTrue(SplitMessages.forResult(connected = false, accepted = false).contains("helper is off"))

    @Test fun helperOffTakesPriorityOverRejection() =
        assertTrue(SplitMessages.forResult(connected = false, accepted = false).contains("helper is off"))

    @Test fun acceptedSaysToggled() =
        assertEquals("Split screen toggled.", SplitMessages.forResult(connected = true, accepted = true))
}
