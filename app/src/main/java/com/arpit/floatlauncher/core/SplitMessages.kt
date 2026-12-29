package com.arpit.floatlauncher.core

/** Plain-words result of the Setup "Test split screen" button. */
object SplitMessages {
    fun forResult(connected: Boolean, accepted: Boolean): String = when {
        !connected ->
            "The split-screen helper is off. Turn it on under Open accessibility in Setup, then try again."
        !accepted -> "Android did not accept the split command. Open an app first, then tap Split."
        else -> "Split screen toggled."
    }
}
