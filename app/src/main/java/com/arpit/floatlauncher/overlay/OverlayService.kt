package com.arpit.floatlauncher.overlay

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.arpit.floatlauncher.core.AppSettings
import com.arpit.floatlauncher.core.Bounds
import com.arpit.floatlauncher.core.OpenDecision
import com.arpit.floatlauncher.core.Screen
import com.arpit.floatlauncher.core.ToolKind
import com.arpit.floatlauncher.core.ToolWindows
import com.arpit.floatlauncher.core.WindowMath
import com.arpit.floatlauncher.data.Prefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Hosts the floating tool windows. It runs as a foreground service while any window is open. */
class OverlayService : Service(), OverlayHost {
    private lateinit var wm: WindowManager
    private lateinit var prefs: Prefs
    private lateinit var settings: AppSettings
    private val windows = LinkedHashMap<ToolKind, FloatWindow>()

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        prefs = Prefs(this)
        settings = prefs.loadSettings()
        Alerts.ensureChannels(this)
        startInForeground()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startInForeground()
        when (intent?.action) {
            ACTION_OPEN -> ToolKind.fromName(intent.getStringExtra(EXTRA_TOOL))?.let { open(it) }
            ACTION_CLOSE_ALL -> closeAll()
        }
        if (windows.isEmpty()) stopSelf()
        return START_NOT_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        windows.values.forEach { it.reclamp() }
    }

    override fun onDestroy() {
        windows.values.forEach { it.close() }
        windows.clear()
        publishOpen()
        super.onDestroy()
    }

    override fun screen(): Screen {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val b = wm.currentWindowMetrics.bounds
            return Screen(b.width(), b.height())
        }
        val dm = resources.displayMetrics
        return Screen(dm.widthPixels, dm.heightPixels)
    }

    override fun onCloseRequested(kind: ToolKind) {
        closeWindow(kind)
    }

    override fun onGeometryChanged(kind: ToolKind, normal: Bounds) {
        if (!settings.rememberPositions) return
        prefs.saveMemory(kind, WindowMath.toFractions(normal, screen()))
    }

    private fun open(tool: ToolKind) {
        when (ToolWindows.decide(windows.keys, tool)) {
            OpenDecision.BringToFront -> windows[tool]?.bringToFront()
            OpenDecision.AtCap -> Toast.makeText(
                this,
                "Four windows are already open. Close one first.",
                Toast.LENGTH_SHORT,
            ).show()
            OpenDecision.Open -> createWindow(tool)
        }
    }

    private fun createWindow(tool: ToolKind) {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Allow 'Draw over other apps' for Float Launcher first.", Toast.LENGTH_LONG).show()
            return
        }
        settings = prefs.loadSettings()
        val s = screen()
        val density = resources.displayMetrics.density
        val minW = WindowMath.dpToPx(WindowMath.MIN_W_DP, density)
        val minH = WindowMath.dpToPx(WindowMath.MIN_H_DP, density)
        val margin = WindowMath.dpToPx(WindowMath.MAXIMISE_MARGIN_DP, density)
        val minVisible = WindowMath.dpToPx(WindowMath.MIN_VISIBLE_DP, density)
        val offset = WindowMath.dpToPx(24, density) * windows.size

        val remembered = if (settings.rememberPositions) prefs.loadMemory(tool) else null
        val raw: Bounds = if (remembered != null) {
            WindowMath.fromFractions(remembered, s)
        } else {
            val (pw, ph) = WindowMath.sizeFor(settings.defaultSize, s, settings.customWidthPct, settings.customHeightPct)
            val placed = WindowMath.place(settings.defaultAnchor, pw, ph, s, margin, minVisible)
            placed.copy(x = placed.x + offset, y = placed.y + offset)
        }
        val (cw, ch) = WindowMath.clampSize(raw.w, raw.h, s, minW, minH)
        val bounds = WindowMath.clampPosition(raw.copy(w = cw, h = ch), s, minVisible)

        val window = FloatWindow(this, wm, tool, settings, this, bounds)
        windows[tool] = window
        try {
            window.show()
        } catch (e: Exception) {
            windows.remove(tool)
            Toast.makeText(this, "Could not open ${tool.label} here.", Toast.LENGTH_SHORT).show()
        }
        afterChange()
    }

    private fun closeWindow(kind: ToolKind) {
        windows.remove(kind)?.close()
        afterChange()
    }

    private fun closeAll() {
        windows.values.toList().forEach { it.close() }
        windows.clear()
        afterChange()
    }

    private fun afterChange() {
        publishOpen()
        if (windows.isEmpty()) {
            stopSelf()
        } else {
            startInForeground()
        }
    }

    private fun publishOpen() {
        _openTools.value = windows.keys.toSet()
    }

    private fun startInForeground() {
        val closeIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, OverlayService::class.java).setAction(ACTION_CLOSE_ALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(this, Alerts.CHANNEL_TOOLS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Floating tools")
            .setContentText("${windows.size} of ${ToolWindows.MAX_WINDOWS} windows open")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, "Close all", closeIntent)
            .build()
        ServiceCompat.startForeground(this, NOTIFICATION_ID, n, FGS_SPECIAL_USE)
    }

    companion object {
        const val ACTION_OPEN = "com.arpit.floatlauncher.action.OPEN"
        const val ACTION_CLOSE_ALL = "com.arpit.floatlauncher.action.CLOSE_ALL"
        const val EXTRA_TOOL = "tool"
        const val NOTIFICATION_ID = 41
        val FGS_SPECIAL_USE: Int = 1 shl 30

        private val _openTools = MutableStateFlow<Set<ToolKind>>(emptySet())

        /** Tools with a window open right now. */
        val openTools: StateFlow<Set<ToolKind>> = _openTools.asStateFlow()

        fun open(ctx: Context, tool: ToolKind) {
            ContextCompat.startForegroundService(
                ctx,
                Intent(ctx, OverlayService::class.java)
                    .setAction(ACTION_OPEN)
                    .putExtra(EXTRA_TOOL, tool.name),
            )
        }

        fun closeAll(ctx: Context) {
            if (_openTools.value.isEmpty()) return
            ContextCompat.startForegroundService(
                ctx,
                Intent(ctx, OverlayService::class.java).setAction(ACTION_CLOSE_ALL),
            )
        }
    }
}
