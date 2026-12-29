package com.arpit.floatlauncher.a11y

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * Only sends the split-screen command when the user taps the test button.
 * It declares no event types, cannot read window content and cannot perform gestures.
 */
class SplitScreenService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        SplitScreenBridge.attach(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        SplitScreenBridge.detach(this)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        SplitScreenBridge.detach(this)
        super.onDestroy()
    }
}

object SplitScreenBridge {
    @Volatile
    private var service: AccessibilityService? = null

    fun attach(s: AccessibilityService) {
        service = s
    }

    fun detach(s: AccessibilityService) {
        if (service === s) service = null
    }

    fun isConnected(): Boolean = service != null

    fun toggleSplit(): Boolean =
        service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN) ?: false
}
