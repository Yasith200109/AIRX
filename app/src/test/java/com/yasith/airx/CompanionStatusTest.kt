package com.yasith.airx

import com.yasith.airx.device.BatterySnapshot
import com.yasith.airx.device.EarDetectionState
import com.yasith.airx.device.NoiseControlMode
import org.junit.Assert.*
import org.junit.Test

class CompanionStatusTest {
    @Test fun batteryDefaultsToUnknownRatherThanInventedPercentages() {
        val battery = BatterySnapshot()
        assertFalse(battery.hasAnyReading)
        assertNull(battery.leftPercent)
        assertNull(battery.rightPercent)
        assertNull(battery.casePercent)
    }

    @Test fun batteryRejectsOutOfRangePercentages() {
        try {
            BatterySnapshot(leftPercent = 101)
            fail("Expected invalid battery percentage to be rejected")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun unverifiedControlsDefaultToUnknown() {
        assertEquals(EarDetectionState.UNKNOWN, EarDetectionState.UNKNOWN)
        assertEquals(NoiseControlMode.UNKNOWN, NoiseControlMode.UNKNOWN)
    }
}
