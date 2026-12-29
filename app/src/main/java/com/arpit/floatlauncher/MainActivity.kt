package com.arpit.floatlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.arpit.floatlauncher.overlay.Alerts
import com.arpit.floatlauncher.ui.AppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Alerts.ensureChannels(this)
        setContent { AppRoot() }
    }
}
