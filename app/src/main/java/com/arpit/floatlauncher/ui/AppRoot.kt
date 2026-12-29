package com.arpit.floatlauncher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import com.arpit.floatlauncher.core.AppSettings
import com.arpit.floatlauncher.data.Prefs

enum class Tab(val label: String, val icon: ImageVector) {
    APPS("Apps", Icons.Filled.Home),
    TOOLS("Tools", Icons.Filled.Build),
    SETUP("Setup", Icons.Filled.Check),
    SETTINGS("Settings", Icons.Filled.Settings),
}

@Composable
fun AppRoot() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var settings by remember { mutableStateOf(prefs.loadSettings()) }
    var tabIndex by rememberSaveable { mutableStateOf(0) }

    val changeSettings: (AppSettings) -> Unit = { updated ->
        settings = updated
        prefs.saveSettings(updated)
    }

    FloatLauncherTheme(settings.theme) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    Tab.values().forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = tabIndex == index,
                            onClick = { tabIndex = index },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            },
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                when (Tab.values()[tabIndex]) {
                    Tab.APPS -> AppsScreen(settings, prefs)
                    Tab.TOOLS -> ToolsScreen()
                    Tab.SETUP -> SetupScreen()
                    Tab.SETTINGS -> SettingsScreen(settings, changeSettings)
                }
            }
        }
    }
}
