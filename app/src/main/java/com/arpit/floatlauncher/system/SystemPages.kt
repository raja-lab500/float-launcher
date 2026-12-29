package com.arpit.floatlauncher.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/** Opens phone settings pages. Each returns false when the page is not available. */
object SystemPages {
    fun overlayPermission(ctx: Context): Boolean =
        open(ctx, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}")))

    fun accessibility(ctx: Context): Boolean = open(ctx, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

    fun developerOptions(ctx: Context): Boolean = open(ctx, Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))

    fun appDetails(ctx: Context): Boolean =
        open(ctx, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", ctx.packageName, null)))

    fun appNotifications(ctx: Context): Boolean =
        open(ctx, Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName))

    private fun open(ctx: Context, intent: Intent): Boolean = try {
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: Exception) {
        false
    }
}
