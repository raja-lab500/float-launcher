package com.arpit.floatlauncher.core

enum class ThemeMode { DARK, LIGHT, AUTO }

data class AppSettings(
    val defaultSize: SizePreset = SizePreset.CUSTOM,
    val customWidthPct: Int = 60,
    val customHeightPct: Int = 60,
    val defaultAnchor: Anchor = Anchor.CENTRE,
    val opacityPct: Int = 95,
    val theme: ThemeMode = ThemeMode.DARK,
    val haptics: Boolean = true,
    val snapToEdge: Boolean = true,
    val rememberPositions: Boolean = true,
)

object SettingsValidation {
    const val MIN_PCT = 20
    const val MAX_PCT = 100
    const val MIN_OPACITY = 40
    const val MAX_OPACITY = 100

    fun sanitise(s: AppSettings): AppSettings = s.copy(
        customWidthPct = s.customWidthPct.coerceIn(MIN_PCT, MAX_PCT),
        customHeightPct = s.customHeightPct.coerceIn(MIN_PCT, MAX_PCT),
        opacityPct = s.opacityPct.coerceIn(MIN_OPACITY, MAX_OPACITY),
    )

    fun parseTheme(raw: String?): ThemeMode = ThemeMode.values().firstOrNull { it.name == raw } ?: ThemeMode.DARK

    fun parseSize(raw: String?): SizePreset = SizePreset.values().firstOrNull { it.name == raw } ?: SizePreset.CUSTOM

    fun parseAnchor(raw: String?): Anchor = Anchor.values().firstOrNull { it.name == raw } ?: Anchor.CENTRE
}
