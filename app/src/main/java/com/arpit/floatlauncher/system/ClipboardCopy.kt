package com.arpit.floatlauncher.system

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

/** Copies plain text to the clipboard. Returns false if the phone refuses. */
object ClipboardCopy {
    fun copy(ctx: Context, text: String): Boolean = try {
        val manager = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText("ADB command", text))
        true
    } catch (e: Exception) {
        false
    }
}
