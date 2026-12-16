package com.yasith.airx

import com.yasith.airx.bluetooth.AirPodsIdentifier
import com.yasith.airx.bluetooth.MatchConfidence
import org.junit.Assert.*
import org.junit.Test

class AirPodsIdentifierTest {
    @Test fun appleManufacturerDataIsCandidate() {
        val result = AirPodsIdentifier.identify("Wireless Audio", setOf(0x004C))
        assertTrue(result.isCandidate)
        assertEquals(MatchConfidence.APPLE_MANUFACTURER_DATA, result.confidence)
    }
    @Test fun airpodsNameIsOnlyAWeakHint() {
        val result = AirPodsIdentifier.identify("Yasith AirPods Pro", emptySet())
        assertTrue(result.isCandidate)
        assertEquals(MatchConfidence.NAME_ONLY, result.confidence)
    }
    @Test fun unrelatedDeviceIsNotCandidate() {
        val result = AirPodsIdentifier.identify("Galaxy Watch", setOf(0x1234))
        assertFalse(result.isCandidate)
        assertEquals(MatchConfidence.NONE, result.confidence)
    }
}