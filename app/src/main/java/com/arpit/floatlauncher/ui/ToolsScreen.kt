package com.arpit.floatlauncher.ui

import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.arpit.floatlauncher.core.ToolKind
import com.arpit.floatlauncher.core.ToolWindows
import com.arpit.floatlauncher.overlay.OverlayService
import com.arpit.floatlauncher.system.SystemPages

@Composable
fun ToolsScreen() {
    val ctx = LocalContext.current
    val openTools by OverlayService.openTools.collectAsState()
    val tick = rememberResumeTick()
    val canDraw = remember(tick) { Settings.canDrawOverlays(ctx) }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "${openTools.size} of ${ToolWindows.MAX_WINDOWS} windows open",
            style = MaterialTheme.typography.titleMedium,
        )
        if (!canDraw) {
            SectionCard {
                Text(
                    "Allow Float Launcher to draw over other apps before the tools can open.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                FilledTonalButton(onClick = {
                    if (!SystemPages.overlayPermission(ctx)) message = "Could not open that settings page on this phone."
                }) {
                    Text("Allow")
                }
            }
        }
        ToolKind.values().forEach { tool ->
            SectionCard {
                Text(tool.label, style = MaterialTheme.typography.titleSmall)
                Text(tool.description, style = MaterialTheme.typography.bodySmall)
                FilledTonalButton(onClick = {
                    if (!canDraw) {
                        message = "Turn on drawing over other apps first."
                    } else {
                        message = ""
                        OverlayService.open(ctx, tool)
                    }
                }) {
                    Text(if (tool in openTools) "Bring to front" else "Open")
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { OverlayService.closeAll(ctx) }, enabled = openTools.isNotEmpty()) {
                Text("Close all")
            }
        }
        if (message.isNotEmpty()) {
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
