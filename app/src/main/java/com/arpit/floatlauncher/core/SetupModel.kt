package com.arpit.floatlauncher.core

/**
 * AVAILABLE: both developer settings read 1.
 * NEEDS_DEV_OPTIONS: the feature exists and a setting is known to be off.
 * UNKNOWN: this phone's answer cannot be read, so the app can only say it cannot verify.
 */
enum class FreeformReadiness { AVAILABLE, NEEDS_DEV_OPTIONS, UNKNOWN }

enum class RowState { DONE, TODO, NOT_APPLICABLE, UNKNOWN }

data class SetupRow(val id: String, val title: String, val state: RowState)

data class SetupInputs(
    val overlay: Boolean?,
    val accessibility: Boolean?,
    val freeform: FreeformReadiness,
    val notifications: Boolean?,
    val sdkInt: Int,
)

object SetupModel {
    /** Value returned by Settings.Global when the key cannot be read. */
    const val SETTING_UNKNOWN = -1
    const val NOTIFICATION_RUNTIME_SDK = 33

    fun readiness(hasFreeformFeature: Boolean, freeformSetting: Int, resizableSetting: Int): FreeformReadiness = when {
        freeformSetting == 1 && resizableSetting == 1 -> FreeformReadiness.AVAILABLE
        hasFreeformFeature && (freeformSetting == 0 || resizableSetting == 0) -> FreeformReadiness.NEEDS_DEV_OPTIONS
        else -> FreeformReadiness.UNKNOWN
    }

    fun rows(i: SetupInputs): List<SetupRow> = listOf(
        SetupRow("overlay", "Draw over other apps", boolState(i.overlay)),
        SetupRow("a11y", "Split screen helper (optional)", boolState(i.accessibility)),
        SetupRow("freeform", "Freeform windows in Developer options", readinessState(i.freeform)),
        SetupRow(
            "notify",
            "Notifications",
            if (i.sdkInt < NOTIFICATION_RUNTIME_SDK) RowState.NOT_APPLICABLE else boolState(i.notifications),
        ),
    )

    /** Counts done rows against rows that apply. N/A rows are left out. */
    fun summary(rows: List<SetupRow>): String {
        val counted = rows.filter { it.state != RowState.NOT_APPLICABLE }
        val done = counted.count { it.state == RowState.DONE }
        return "$done of ${counted.size} done"
    }

    private fun boolState(v: Boolean?): RowState = when (v) {
        true -> RowState.DONE
        false -> RowState.TODO
        null -> RowState.UNKNOWN
    }

    private fun readinessState(r: FreeformReadiness): RowState = when (r) {
        FreeformReadiness.AVAILABLE -> RowState.DONE
        FreeformReadiness.NEEDS_DEV_OPTIONS -> RowState.TODO
        FreeformReadiness.UNKNOWN -> RowState.UNKNOWN
    }
}
