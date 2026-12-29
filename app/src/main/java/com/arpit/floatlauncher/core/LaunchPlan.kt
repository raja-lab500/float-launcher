package com.arpit.floatlauncher.core

/**
 * What an app launch achieved, as far as the app can tell from outside.
 * Only ForcedFreeform asks Android for a floating window, and even that is not verified for other apps.
 */
sealed class LaunchResult {
    /** Android accepted the request for a freeform (floating) window. Not verified for other apps. */
    object ForcedFreeform : LaunchResult()

    /** Opened with a window size, but no freeform request got through. */
    object BoundsOnly : LaunchResult()

    /** Opened beside the current app using the split-screen flag. */
    object Adjacent : LaunchResult()

    data class Failed(val reason: String) : LaunchResult()
}

/** One way of starting an app. They are tried in order until one does not throw. */
enum class LaunchAttempt { FORCED_FREEFORM, ADJACENT_FLAG, PLAIN_WITH_BOUNDS }

object LaunchPlan {
    /**
     * Split asks only for the split-screen flag. A window with bounds tries a forced freeform
     * window first, then the split flag, then plain bounds. Without bounds it is a plain launch.
     */
    fun attempts(split: Boolean, hasBounds: Boolean): List<LaunchAttempt> = when {
        split -> listOf(LaunchAttempt.ADJACENT_FLAG)
        hasBounds -> listOf(
            LaunchAttempt.FORCED_FREEFORM,
            LaunchAttempt.ADJACENT_FLAG,
            LaunchAttempt.PLAIN_WITH_BOUNDS,
        )
        else -> listOf(LaunchAttempt.PLAIN_WITH_BOUNDS)
    }

    fun resultFor(attempt: LaunchAttempt): LaunchResult = when (attempt) {
        LaunchAttempt.FORCED_FREEFORM -> LaunchResult.ForcedFreeform
        LaunchAttempt.ADJACENT_FLAG -> LaunchResult.Adjacent
        LaunchAttempt.PLAIN_WITH_BOUNDS -> LaunchResult.BoundsOnly
    }

    fun failure(label: String): LaunchResult.Failed =
        LaunchResult.Failed("$label cannot be opened right now.")

    /** Honest, plain words for the snackbar. Never claims a floating window it cannot confirm. */
    fun message(result: LaunchResult, label: String): String = when (result) {
        LaunchResult.ForcedFreeform ->
            "Asked Android for a floating window for $label. We cannot check that it floated. " +
                "If it opened full screen, use the ADB steps in Setup."
        LaunchResult.BoundsOnly ->
            "Opened $label with a window size. Android may still have shown it full screen. " +
                "If it did, use the ADB steps in Setup."
        LaunchResult.Adjacent -> "Opened $label next to the current app."
        is LaunchResult.Failed -> result.reason
    }
}
