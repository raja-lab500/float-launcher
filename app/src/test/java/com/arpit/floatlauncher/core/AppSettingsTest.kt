package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsTest {
    @Test fun defaults() {
        val s = AppSettings()
        assertEquals(95, s.opacityPct)
        assertEquals(ThemeMode.DARK, s.theme)
        assertTrue(s.haptics)
        assertTrue(s.snapToEdge)
        assertTrue(s.rememberPositions)
    }

    @Test fun sanitiseClampsOutOfRangeValues() {
        val s = SettingsValidation.sanitise(AppSettings(customWidthPct = 5, customHeightPct = 150, opacityPct = 10))
        assertEquals(20, s.customWidthPct)
        assertEquals(100, s.customHeightPct)
        assertEquals(40, s.opacityPct)
    }

    @Test fun sanitiseKeepsValidValues() {
        val s = AppSettings(opacityPct = 100)
        assertEquals(s, SettingsValidation.sanitise(s))
    }

    @Test fun parseThemeFallsBackToDark() {
        assertEquals(ThemeMode.LIGHT, SettingsValidation.parseTheme("LIGHT"))
        assertEquals(ThemeMode.DARK, SettingsValidation.parseTheme("bogus"))
        assertEquals(ThemeMode.DARK, SettingsValidation.parseTheme(null))
    }

    @Test fun parseSizeFallsBackToCustom() {
        assertEquals(SizePreset.LARGE, SettingsValidation.parseSize("LARGE"))
        assertEquals(SizePreset.CUSTOM, SettingsValidation.parseSize(null))
    }

    @Test fun parseAnchorFallsBackToCentre() {
        assertEquals(Anchor.TOP, SettingsValidation.parseAnchor("TOP"))
        assertEquals(Anchor.CENTRE, SettingsValidation.parseAnchor("x"))
    }
}
