package com.yasith.airx

import com.yasith.airx.device.BatterySnapshot
import com.yasith.airx.device.CompanionFeatureStatus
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

    @Test fun unverifiedCompanionFeaturesDefaultToUnknown() {
        val status = CompanionFeatureStatus()
        assertEquals(EarDetectionState.UNKNOWN, status.earDetection)
        assertEquals(NoiseControlMode.UNKNOWN, status.noiseControl)
        assertFalse(status.battery.hasAnyReading)
    }

    @Test fun validBatteryPercentagesAreAccepted() {
        val battery = BatterySnapshot(leftPercent = 87, rightPercent = 91, casePercent = 64, source = "test")
        assertTrue(battery.hasAnyReading)
        assertEquals(87, battery.leftPercent)
    }
}
