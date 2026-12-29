package com.arpit.floatlauncher.ui

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arpit.floatlauncher.core.AdbCommands
import com.arpit.floatlauncher.core.AppCatalog
import com.arpit.floatlauncher.core.AppEntry
import com.arpit.floatlauncher.core.AppSettings
import com.arpit.floatlauncher.core.LaunchPlan
import com.arpit.floatlauncher.data.Prefs
import com.arpit.floatlauncher.system.ClipboardCopy
import com.arpit.floatlauncher.system.FreeformLauncher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun loadApps(ctx: android.content.Context): List<AppEntry> {
    val pm = ctx.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .filter { it.activityInfo.packageName != ctx.packageName }
        .map {
            AppEntry(
                label = it.loadLabel(pm).toString(),
                packageName = it.activityInfo.packageName,
                activityName = it.activityInfo.name,
            )
        }
        .distinctBy { it.packageName }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppsScreen(settings: AppSettings, prefs: Prefs) {
    val ctx = LocalContext.current
    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var favourites by remember { mutableStateOf(prefs.favourites()) }
    var message by remember { mutableStateOf("") }
    var adbApp by remember { mutableStateOf<AppEntry?>(null) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { loadApps(ctx) }
        loaded = true
    }

    val list = remember(apps, favourites, query) { AppCatalog.visible(apps, favourites, query) }

    fun launch(app: AppEntry, split: Boolean) {
        val result = if (split) {
            FreeformLauncher.launch(ctx, app, null, true)
        } else {
            val bounds = FreeformLauncher.boundsFor(
                ctx,
                settings.defaultSize,
                settings.customWidthPct,
                settings.customHeightPct,
                settings.defaultAnchor,
            )
            FreeformLauncher.launch(ctx, app, bounds, false)
        }
        message = LaunchPlan.message(result, app.label)
    }

    adbApp?.let { app ->
        AlertDialog(
            onDismissRequest = { adbApp = null },
            title = { Text("Copy ADB freeform command") },
            text = {
                Text(
                    "Copies a command for ${app.label}. Run it on a computer connected to this phone with ADB. " +
                        "It asks Android to open the app in a floating window. Turn on the two Setup commands first.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val command = AdbCommands.startFreeform(app.packageName, app.activityName)
                    message = when {
                        command == null -> "This app's name cannot be used in a command on this phone."
                        ClipboardCopy.copy(ctx, command) -> "Copied the command for ${app.label}. Paste it into a terminal on your computer."
                        else -> "Could not copy on this phone."
                    }
                    adbApp = null
                }) { Text("Copy") }
            },
            dismissButton = {
                TextButton(onClick = { adbApp = null }) { Text("Cancel") }
            },
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            label = { Text("Search apps") },
            modifier = Modifier.fillMaxWidth(),
        )
        if (message.isNotEmpty()) {
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!loaded) {
            Text("Loading apps...", style = MaterialTheme.typography.bodyMedium)
        } else if (list.isEmpty()) {
            Text("No apps match that search.", style = MaterialTheme.typography.bodyMedium)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(list, key = { it.packageName + "/" + it.activityName }) { app ->
                val isFav = app.packageName in favourites
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .combinedClickable(onClick = {}, onLongClick = { adbApp = app }),
                        )
                        TextButton(onClick = {
                            prefs.toggleFavourite(app.packageName)
                            favourites = prefs.favourites()
                        }) {
                            Text(if (isFav) "Favourite" else "Add favourite", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(onClick = { launch(app, false) }) { Text("Window") }
                        TextButton(onClick = { launch(app, true) }) { Text("Split") }
                    }
                }
            }
        }
    }
}
