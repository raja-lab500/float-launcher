package com.arpit.floatlauncher.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arpit.floatlauncher.core.Anchor
import com.arpit.floatlauncher.core.AppSettings
import com.arpit.floatlauncher.core.SettingsValidation
import com.arpit.floatlauncher.core.SizePreset
import com.arpit.floatlauncher.core.ThemeMode
import kotlin.math.roundToInt

@Composable
private fun Heading(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun Choice(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, modifier = Modifier.padding(start = 6.dp))
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun SettingsScreen(settings: AppSettings, onChange: (AppSettings) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.titleLarge)

        Heading("Default window size")
        SizePreset.values().forEach { preset ->
            val label = if (preset == SizePreset.CUSTOM) {
                preset.label
            } else {
                "${preset.label} (${preset.widthPct}% by ${preset.heightPct}%)"
            }
            Choice(label, settings.defaultSize == preset) { onChange(settings.copy(defaultSize = preset)) }
        }
        if (settings.defaultSize == SizePreset.CUSTOM) {
            Text("Width ${settings.customWidthPct}%", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.customWidthPct.toFloat(),
                onValueChange = { onChange(settings.copy(customWidthPct = it.roundToInt())) },
                valueRange = SettingsValidation.MIN_PCT.toFloat()..SettingsValidation.MAX_PCT.toFloat(),
                steps = SettingsValidation.MAX_PCT - SettingsValidation.MIN_PCT - 1,
            )
            Text("Height ${settings.customHeightPct}%", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = settings.customHeightPct.toFloat(),
                onValueChange = { onChange(settings.copy(customHeightPct = it.roundToInt())) },
                valueRange = SettingsValidation.MIN_PCT.toFloat()..SettingsValidation.MAX_PCT.toFloat(),
                steps = SettingsValidation.MAX_PCT - SettingsValidation.MIN_PCT - 1,
            )
        }

        Heading("Where new windows appear")
        val anchors = listOf(
            Anchor.CENTRE to "Centre",
            Anchor.LEFT to "Left",
            Anchor.RIGHT to "Right",
            Anchor.TOP to "Top",
            Anchor.BOTTOM to "Bottom",
        )
        anchors.forEach { (anchor, label) ->
            Choice(label, settings.defaultAnchor == anchor) { onChange(settings.copy(defaultAnchor = anchor)) }
        }

        Heading("Window transparency")
        Text("Opacity ${settings.opacityPct}%", style = MaterialTheme.typography.bodySmall)
        Slider(
            value = settings.opacityPct.toFloat(),
            onValueChange = { onChange(settings.copy(opacityPct = it.roundToInt())) },
            valueRange = SettingsValidation.MIN_OPACITY.toFloat()..SettingsValidation.MAX_OPACITY.toFloat(),
            steps = SettingsValidation.MAX_OPACITY - SettingsValidation.MIN_OPACITY - 1,
        )

        Heading("Theme")
        Choice("Dark", settings.theme == ThemeMode.DARK) { onChange(settings.copy(theme = ThemeMode.DARK)) }
        Choice("Light", settings.theme == ThemeMode.LIGHT) { onChange(settings.copy(theme = ThemeMode.LIGHT)) }
        Choice("Follow the phone", settings.theme == ThemeMode.AUTO) { onChange(settings.copy(theme = ThemeMode.AUTO)) }

        Heading("Behaviour")
        ToggleRow("Small vibration on taps", settings.haptics) { onChange(settings.copy(haptics = it)) }
        ToggleRow("Snap to screen edges", settings.snapToEdge) { onChange(settings.copy(snapToEdge = it)) }
        ToggleRow("Remember window positions", settings.rememberPositions) {
            onChange(settings.copy(rememberPositions = it))
        }

        Heading("About and limits")
        SectionCard {
            Text(
                "Float Launcher version 1.0.0. Your data stays on this phone. The only thing that leaves it is " +
                    "web traffic when you browse in the Browser tool. There is no analytics and no tracking.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "Limits: freeform windows depend on the phone's own settings, and some apps choose their own " +
                    "size. The mini tools only float while the app is running. Phone makers change these " +
                    "settings often, so some steps may look different on your phone.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
