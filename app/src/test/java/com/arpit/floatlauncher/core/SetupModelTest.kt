package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupModelTest {
    private fun inputs(
        overlay: Boolean? = true,
        a11y: Boolean? = true,
        freeform: FreeformReadiness = FreeformReadiness.AVAILABLE,
        notify: Boolean? = true,
        sdk: Int = 34,
    ) = SetupInputs(overlay, a11y, freeform, notify, sdk)

    @Test fun featureMissingAndSettingsOffCannotVerify() =
        assertEquals(FreeformReadiness.UNKNOWN, SetupModel.readiness(false, 0, 0))

    @Test fun bothSettingsOnIsAvailable() =
        assertEquals(FreeformReadiness.AVAILABLE, SetupModel.readiness(true, 1, 1))

    @Test fun bothSettingsOnIsAvailableEvenWithoutFeature() =
        assertEquals(FreeformReadiness.AVAILABLE, SetupModel.readiness(false, 1, 1))

    @Test fun unreadableSettingsCannotVerify() =
        assertEquals(
            FreeformReadiness.UNKNOWN,
            SetupModel.readiness(true, SetupModel.SETTING_UNKNOWN, SetupModel.SETTING_UNKNOWN),
        )

    @Test fun freeformOffWithFeatureNeedsDeveloperOptions() =
        assertEquals(FreeformReadiness.NEEDS_DEV_OPTIONS, SetupModel.readiness(true, 0, 1))

    @Test fun resizableOffWithFeatureNeedsDeveloperOptions() =
        assertEquals(FreeformReadiness.NEEDS_DEV_OPTIONS, SetupModel.readiness(true, 1, 0))

    @Test fun allDoneSummary() = assertEquals("4 of 4 done", SetupModel.summary(SetupModel.rows(inputs())))

    @Test fun notificationsRowIsNotApplicableBelowApi33() {
        val rows = SetupModel.rows(inputs(freeform = FreeformReadiness.UNKNOWN, notify = null, sdk = 30, a11y = false))
        assertEquals(RowState.NOT_APPLICABLE, rows.first { it.id == "notify" }.state)
        assertEquals("1 of 3 done", SetupModel.summary(rows))
    }

    @Test fun unknownRowsCountAsNotDone() {
        val rows = SetupModel.rows(inputs(a11y = null, notify = false))
        assertEquals(RowState.UNKNOWN, rows.first { it.id == "a11y" }.state)
        assertEquals(RowState.TODO, rows.first { it.id == "notify" }.state)
        assertEquals("2 of 4 done", SetupModel.summary(rows))
    }

    @Test fun rowIdsAreStable() =
        assertEquals(listOf("overlay", "a11y", "freeform", "notify"), SetupModel.rows(inputs()).map { it.id })

    @Test fun emptySummary() = assertEquals("0 of 0 done", SetupModel.summary(emptyList()))

    @Test fun freeformRowIsNeverNotApplicable() {
        for (state in FreeformReadiness.values()) {
            val row = SetupModel.rows(inputs(freeform = state)).first { it.id == "freeform" }
            assertFalse("state $state", row.state == RowState.NOT_APPLICABLE)
        }
    }

    @Test fun freeformStatesMapToDoneTodoAndUnknown() {
        fun freeformState(r: FreeformReadiness) = SetupModel.rows(inputs(freeform = r)).first { it.id == "freeform" }.state
        assertEquals(RowState.DONE, freeformState(FreeformReadiness.AVAILABLE))
        assertEquals(RowState.TODO, freeformState(FreeformReadiness.NEEDS_DEV_OPTIONS))
        assertEquals(RowState.UNKNOWN, freeformState(FreeformReadiness.UNKNOWN))
    }

    @Test fun unknownFreeformCountsAsNotDone() {
        val rows = SetupModel.rows(inputs(freeform = FreeformReadiness.UNKNOWN))
        assertTrue(SetupModel.summary(rows).startsWith("3 of 4"))
    }
}
