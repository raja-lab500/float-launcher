package com.arpit.floatlauncher.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.arpit.floatlauncher.a11y.SplitScreenBridge
import com.arpit.floatlauncher.core.Anchor
import com.arpit.floatlauncher.core.AppEntry
import com.arpit.floatlauncher.core.AdbCommands
import com.arpit.floatlauncher.core.FreeformReadiness
import com.arpit.floatlauncher.core.LaunchPlan
import com.arpit.floatlauncher.core.LaunchResult
import com.arpit.floatlauncher.core.RowState
import com.arpit.floatlauncher.core.SetupModel
import com.arpit.floatlauncher.core.SetupRow
import com.arpit.floatlauncher.core.SizePreset
import com.arpit.floatlauncher.core.SplitMessages
import com.arpit.floatlauncher.system.ClipboardCopy
import com.arpit.floatlauncher.system.FreeformLauncher
import com.arpit.floatlauncher.system.Readiness
import com.arpit.floatlauncher.system.SystemPages

private fun explain(id: String): String = when (id) {
    "overlay" -> "Needed so the mini tools can float over other apps."
    "a11y" -> "Optional. Lets the Split button work from the app list. The helper reads no screen content."
    "freeform" -> "Needed for floating windows. Turn on Freeform windows and Force activities to be resizeable " +
        "in Developer options, then restart the phone if asked."
    "notify" -> "Lets the timer alert you when it finishes."
    else -> ""
}

private fun stateText(row: SetupRow): String = when (row.state) {
    RowState.DONE -> if (row.id == "freeform") "Turned on in Developer options." else "Done"
    RowState.TODO -> "To do"
    RowState.NOT_APPLICABLE -> "Not needed on this phone"
    RowState.UNKNOWN -> if (row.id == "freeform") {
        "Can't verify whether this phone lets apps open in a floating window. Try the Test freeform button."
    } else {
        "Could not check"
    }
}

@Composable
fun SetupScreen() {
    val ctx = LocalContext.current
    val tick = rememberResumeTick()
    val inputs = remember(tick) { Readiness.snapshot(ctx) }
    val rows = SetupModel.rows(inputs)
    var message by remember { mutableStateOf("") }

    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        message = if (granted) {
            "Notifications are on."
        } else {
            "Notifications stay off. The timer still works, but no alert pops up."
        }
    }

    fun copyCommand(text: String) {
        message = if (ClipboardCopy.copy(ctx, text)) {
            "Copied. Paste it into a terminal on your computer."
        } else {
            "Could not copy on this phone."
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Setup", style = MaterialTheme.typography.titleLarge)
        Text(SetupModel.summary(rows), style = MaterialTheme.typography.bodyMedium)

        rows.forEach { row ->
            SectionCard {
                Text(row.title, style = MaterialTheme.typography.titleSmall)
                Text(stateText(row), style = MaterialTheme.typography.bodyMedium)
                Text(explain(row.id), style = MaterialTheme.typography.bodySmall)
                when (row.id) {
                    "overlay" -> if (row.state != RowState.DONE) {
                        FilledTonalButton(onClick = {
                            if (!SystemPages.overlayPermission(ctx)) message = "Could not open that settings page on this phone."
                        }) { Text("Open permission") }
                    }
                    "a11y" -> {
                        if (row.state != RowState.DONE) {
                            FilledTonalButton(onClick = {
                                if (!SystemPages.accessibility(ctx)) message = "Could not open that settings page on this phone."
                            }) { Text("Open accessibility") }
                        } else {
                            FilledTonalButton(onClick = {
                                val connected = SplitScreenBridge.isConnected()
                                val accepted = connected && SplitScreenBridge.toggleSplit()
                                message = SplitMessages.forResult(connected, accepted)
                            }) { Text("Test split screen") }
                        }
                    }
                    "freeform" -> {
                        if (inputs.freeform != FreeformReadiness.AVAILABLE) {
                            FilledTonalButton(onClick = {
                                if (!SystemPages.developerOptions(ctx) && !SystemPages.appDetails(ctx)) {
                                    message = "Could not open settings on this phone. Open Developer options yourself."
                                }
                            }) { Text("Open Developer options") }
                        }
                        FilledTonalButton(onClick = {
                            val bounds = FreeformLauncher.boundsFor(ctx, SizePreset.MEDIUM, 60, 60, Anchor.CENTRE)
                            val test = AppEntry("Freeform test", ctx.packageName, FreeformLauncher.TEST_ACTIVITY)
                            message = when (val result = FreeformLauncher.launch(ctx, test, bounds, false)) {
                                is LaunchResult.Failed -> result.reason
                                else -> "The test window opened. Its screen says what Android did with it."
                            }
                        }) { Text("Test freeform") }
                    }
                    "notify" -> if (row.state == RowState.TODO) {
                        FilledTonalButton(onClick = {
                            if (Build.VERSION.SDK_INT >= 33) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }) { Text("Allow notifications") }
                    }
                }
            }
        }

        SectionCard {
            Text("Make floating windows work (one-time, needs a computer)", style = MaterialTheme.typography.titleSmall)
            Text(
                "Some phones ignore the floating-window request from apps. A computer can switch the setting on " +
                    "using ADB, Android's developer tool. On the phone, open Developer options and turn on " +
                    "Wireless debugging (it shows a pairing code and address for the computer), or USB debugging. " +
                    "Connect the computer, then paste each command into a terminal there. Restart the phone if asked.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(AdbCommands.enableFreeform(), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            FilledTonalButton(onClick = { copyCommand(AdbCommands.enableFreeform()) }) {
                Text("Copy: turn on freeform windows")
            }
            Text(AdbCommands.forceResizable(), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            FilledTonalButton(onClick = { copyCommand(AdbCommands.forceResizable()) }) {
                Text("Copy: force apps to be resizable")
            }
            Text(
                "For one app, long-press its name in the Apps tab to copy a command that opens it in a floating window.",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        SectionCard {
            Text("Xiaomi, Redmi and POCO phones", style = MaterialTheme.typography.titleSmall)
            Text(
                "The menu names can differ by version. Look for Draw over other apps under Permissions or Other permissions. " +
                    "Freeform windows are in Developer options. Some phones also have a Floating windows setting that should be on. " +
                    "If a page does not open, search the phone's settings for the name above.",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        if (message.isNotEmpty()) {
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
