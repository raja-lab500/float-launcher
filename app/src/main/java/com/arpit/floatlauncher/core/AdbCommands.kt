package com.arpit.floatlauncher.core

/**
 * Builds the ADB commands the Setup card and the Apps long-press menu copy to the clipboard.
 * The phone never runs these itself; a computer connected with ADB does.
 */
object AdbCommands {
    const val FREEFORM_SETTING = "enable_freeform_support"
    const val RESIZABLE_SETTING = "force_resizable_activities"
    const val WINDOWING_MODE_FREEFORM = 5

    private val PACKAGE = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)*\$")
    private val ACTIVITY = Regex("^[A-Za-z_][A-Za-z0-9_\$]*(\\.[A-Za-z_][A-Za-z0-9_\$]*)*\$")

    fun enableFreeform(): String = "adb shell settings put global $FREEFORM_SETTING 1"

    fun forceResizable(): String = "adb shell settings put global $RESIZABLE_SETTING 1"

    /**
     * Starts one app in a freeform window. Returns null when the package or activity name
     * is not a plain Java-style name, so nothing unsafe is ever put into a command.
     * A "$" in an inner-class name is escaped for the phone's shell, and the whole device
     * command is single-quoted for the computer's shell.
     */
    fun startFreeform(packageName: String, activityName: String): String? {
        if (!PACKAGE.matches(packageName) || !ACTIVITY.matches(activityName)) return null
        val component = packageName + "/" + activityName.replace("\$", "\\\$")
        val deviceCommand = "am start -n $component --windowingMode $WINDOWING_MODE_FREEFORM"
        return "adb shell " + quote(deviceCommand)
    }

    /** Wraps text in single quotes for a POSIX shell. */
    fun quote(text: String): String = "'" + text.replace("'", "'\\''") + "'"
}
