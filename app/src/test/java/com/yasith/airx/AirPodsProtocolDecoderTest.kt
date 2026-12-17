package com.yasith.airx

import com.yasith.airx.device.EarDetectionState
import com.yasith.airx.device.NoiseControlMode
import com.yasith.airx.protocol.*
import org.junit.Assert.*
import org.junit.Test

class AirPodsProtocolDecoderTest {
    @Test fun decodesDocumentedThreeComponentBatteryNotification() {
        val packet = bytes("04 00 04 00 04 00 03 02 01 64 02 01 04 01 63 01 01 08 01 11 02 01")
        val result = AirPodsProtocolDecoder.decode(packet) as DecodeResult.Event
        val battery = result.value as AirPodsProtocolEvent.Battery
        assertEquals(100, battery.snapshot.leftPercent)
        assertEquals(99, battery.snapshot.rightPercent)
        assertEquals(17, battery.snapshot.casePercent)
        assertEquals(BatteryComponentStatus.DISCHARGING, battery.componentStatuses[BatteryComponent.LEFT])
        assertEquals(BatteryComponentStatus.CHARGING, battery.componentStatuses[BatteryComponent.RIGHT])
    }
    @Test fun decodesEarDetectionNotification() {
        val result = AirPodsProtocolDecoder.decode(bytes("04 00 04 00 06 00 00 01")) as DecodeResult.Event
        assertEquals(EarDetectionState.IN_EAR, (result.value as AirPodsProtocolEvent.EarDetection).state)
    }
    @Test fun decodesNoiseControlNotification() {
        val result = AirPodsProtocolDecoder.decode(bytes("04 00 04 00 09 00 0D 02 00 00 00")) as DecodeResult.Event
        assertEquals(NoiseControlMode.NOISE_CANCELLATION, (result.value as AirPodsProtocolEvent.NoiseControl).mode)
    }
    @Test fun rejectsTruncatedAndMalformedBatteryPackets() {
        assertTrue(AirPodsProtocolDecoder.decode(bytes("04 00 04 00 04 00 03 02")).isIgnored())
        assertTrue(AirPodsProtocolDecoder.decode(bytes("04 00 04 00 04 00 01 02 01 65 02 01")).isIgnored())
    }
    @Test fun rejectsUnknownHeaderAndUnknownMode() {
        assertTrue(AirPodsProtocolDecoder.decode(bytes("01 02 03 04 06 00 00 00")).isIgnored())
        assertTrue(AirPodsProtocolDecoder.decode(bytes("04 00 04 00 09 00 0D 09 00 00 00")).isIgnored())
    }
    private fun DecodeResult.isIgnored() = this is DecodeResult.Ignored
    private fun bytes(hex: String): ByteArray = hex.split(" ").map { it.toInt(16).toByte() }.toByteArray()
}