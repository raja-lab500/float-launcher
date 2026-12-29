package com.arpit.floatlauncher.system

import android.app.Activity
import android.content.res.Configuration
import android.os.Bundle
import android.widget.TextView

/**
 * Built-in test window. It is the only thing this app can check: it reads its own window mode
 * and says what Android gave it. Other apps cannot be checked from here.
 */
class FreeformTestActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (16 * resources.displayMetrics.density).toInt()
        status = TextView(this).apply {
            setPadding(pad, pad, pad, pad)
            textSize = 16f
            text = "Checking this window..."
        }
        setContentView(status)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onMultiWindowModeChanged(isInMultiWindowMode: Boolean, newConfig: Configuration) {
        super.onMultiWindowModeChanged(isInMultiWindowMode, newConfig)
        refresh()
    }

    private fun refresh() {
        HiddenApi.ensureExempt()
        val mode = windowingModeOrNull()
        status.text = when {
            mode == FreeformLauncher.WINDOWING_MODE_FREEFORM ->
                "Android opened this test as a floating window. Freeform mode is working on this phone."
            mode != null && isInMultiWindowMode ->
                "Android opened this test in a split or small window, not as a floating window."
            mode != null ->
                "Android opened this test full screen. Use the ADB steps in Setup to allow floating windows."
            isInMultiWindowMode ->
                "Android shows this test in a small window. Could not tell whether it is a floating window."
            else ->
                "Could not tell how Android opened this test. If it is full screen, use the ADB steps in Setup."
        }
    }

    /** Reads the window mode through reflection. Null when this phone does not expose it. */
    private fun windowingModeOrNull(): Int? = try {
        val config = resources.configuration
        val windowConfiguration = Configuration::class.java.getField("windowConfiguration").get(config)
        windowConfiguration.javaClass.getMethod("getWindowingMode").invoke(windowConfiguration) as Int
    } catch (t: Throwable) {
        null
    }
}
