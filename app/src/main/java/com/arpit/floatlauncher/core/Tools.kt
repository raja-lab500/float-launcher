package com.arpit.floatlauncher.core

enum class ToolKind(val label: String, val description: String) {
    CALCULATOR("Calculator", "Scientific calculator with brackets, percent and functions."),
    NOTES("Notes", "Quick notes with a simple checklist. Saves as you type."),
    BROWSER("Browser", "Small web window for web pages only. JavaScript is off until you turn it on."),
    TIMER("Timer & stopwatch", "Countdown with presets, and a stopwatch with laps.");

    companion object {
        fun fromName(name: String?): ToolKind? = values().firstOrNull { it.name == name }
    }
}

sealed class OpenDecision {
    object Open : OpenDecision()
    object BringToFront : OpenDecision()
    object AtCap : OpenDecision()
}

/** One window per tool, at most four at once. */
object ToolWindows {
    const val MAX_WINDOWS = 4

    fun decide(open: Set<ToolKind>, tool: ToolKind): OpenDecision = when {
        tool in open -> OpenDecision.BringToFront
        open.size >= MAX_WINDOWS -> OpenDecision.AtCap
        else -> OpenDecision.Open
    }
}
