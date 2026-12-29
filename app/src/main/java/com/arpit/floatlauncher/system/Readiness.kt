package com.arpit.floatlauncher.system

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.arpit.floatlauncher.a11y.SplitScreenService
import com.arpit.floatlauncher.core.AdbCommands
import com.arpit.floatlauncher.core.SetupInputs
import com.arpit.floatlauncher.core.SetupModel

/** Reads the phone state for the Setup checklist. Reads only, changes nothing. */
object Readiness {
    private const val FREEFORM_FEATURE = "android.software.freeform_window_management"

    fun snapshot(ctx: Context): SetupInputs {
        val overlay = Settings.canDrawOverlays(ctx)
        val accessibility = isAccessibilityOn(ctx)
        val hasFeature = ctx.packageManager.hasSystemFeature(FREEFORM_FEATURE)
        val freeformSetting = readGlobal(ctx, AdbCommands.FREEFORM_SETTING)
        val resizableSetting = readGlobal(ctx, AdbCommands.RESIZABLE_SETTING)
        val notifications: Boolean? = if (Build.VERSION.SDK_INT >= SetupModel.NOTIFICATION_RUNTIME_SDK) {
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED && NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        } else {
            null
        }
        return SetupInputs(
            overlay = overlay,
            accessibility = accessibility,
            freeform = SetupModel.readiness(hasFeature, freeformSetting, resizableSetting),
            notifications = notifications,
            sdkInt = Build.VERSION.SDK_INT,
        )
    }

    private fun readGlobal(ctx: Context, key: String): Int = try {
        Settings.Global.getInt(ctx.contentResolver, key, SetupModel.SETTING_UNKNOWN)
    } catch (e: Exception) {
        SetupModel.SETTING_UNKNOWN
    }

    private fun isAccessibilityOn(ctx: Context): Boolean {
        val enabled = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        val target = ComponentName(ctx, SplitScreenService::class.java).flattenToString()
        return enabled.split(':').any { it.equals(target, ignoreCase = true) }
    }
}
