package com.arpit.floatlauncher.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.arpit.floatlauncher.core.ThemeMode

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF0B1020),
    secondary = Color(0xFFA78BFA),
    background = Color(0xFF0B1020),
    onBackground = Color(0xFFE8ECF4),
    surface = Color(0xFF121A2E),
    onSurface = Color(0xFFE8ECF4),
    surfaceVariant = Color(0xFF1C2740),
    onSurfaceVariant = Color(0xFFB6BFCF),
    error = Color(0xFFFF8A80),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1A5FB4),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF6D4AFF),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE6EAF2),
    onSurfaceVariant = Color(0xFF45506A),
    error = Color(0xFFB3261E),
)

@Composable
fun FloatLauncherTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
