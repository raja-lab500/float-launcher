package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdbCommandsTest {
    @Test fun enableFreeformCommandIsExact() =
        assertEquals("adb shell settings put global enable_freeform_support 1", AdbCommands.enableFreeform())

    @Test fun forceResizableCommandIsExact() =
        assertEquals("adb shell settings put global force_resizable_activities 1", AdbCommands.forceResizable())

    @Test fun startFreeformBuildsQuotedCommand() =
        assertEquals(
            "adb shell 'am start -n com.example.app/com.example.app.MainActivity --windowingMode 5'",
            AdbCommands.startFreeform("com.example.app", "com.example.app.MainActivity"),
        )

    @Test fun innerClassDollarIsEscapedForPhoneShell() =
        assertEquals(
            "adb shell 'am start -n com.example.app/com.example.app.Outer\\\$Inner --windowingMode 5'",
            AdbCommands.startFreeform("com.example.app", "com.example.app.Outer\$Inner"),
        )

    @Test fun underscoresAndDigitsAreAllowed() =
        assertEquals(
            "adb shell 'am start -n com.my_app2.x/com.my_app2.x.Main1 --windowingMode 5'",
            AdbCommands.startFreeform("com.my_app2.x", "com.my_app2.x.Main1"),
        )

    @Test fun shellInjectionInPackageIsRejected() =
        assertNull(AdbCommands.startFreeform("com.example; rm -rf /", "com.example.Main"))

    @Test fun quoteInActivityIsRejected() =
        assertNull(AdbCommands.startFreeform("com.example", "com.example.Main'"))

    @Test fun spaceInActivityIsRejected() =
        assertNull(AdbCommands.startFreeform("com.example", "com.example.Main Activity"))

    @Test fun emptyNamesAreRejected() {
        assertNull(AdbCommands.startFreeform("", "com.example.Main"))
        assertNull(AdbCommands.startFreeform("com.example", ""))
    }

    @Test fun packageStartingWithDigitIsRejected() =
        assertNull(AdbCommands.startFreeform("1com.example", "1com.example.Main"))

    @Test fun quoteEscapesSingleQuotes() {
        assertEquals("'plain'", AdbCommands.quote("plain"))
        assertEquals("'it'\\''s'", AdbCommands.quote("it's"))
    }
}
