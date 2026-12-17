package com.yasith.airx

import com.yasith.airx.device.EarDetectionState
import com.yasith.airx.device.NoiseControlMode
import com.yasith.airx.protocol.AirPodsTelemetryController
import com.yasith.airx.protocol.DecodeResult
import org.junit.Assert.*
import org.junit.Test

class AirPodsTelemetryControllerTest {
    @Test fun batteryPacketUpdatesOnlyBatteryTelemetry() {
        val controller = AirPodsTelemetryController { 1234L }
        val packet = byteArrayOf(
            4, 0, 4, 0, 4, 0, 3,
            4, 1, 100.toByte(), 2, 1,
            2, 1, 99, 1, 1,
            8, 1, 17, 2, 1
        )

        val result = controller.acceptFramedPacket(packet)
        val state = controller.snapshot()

        assertTrue(result is DecodeResult.Event)
        assertEquals(100, state.battery.leftPercent)
        assertEquals(99, state.battery.rightPercent)
        assertEquals(17, state.battery.casePercent)
        assertEquals(EarDetectionState.UNKNOWN, state.earDetection)
        assertEquals(1234L, state.lastUpdatedAtMillis)
    }

    @Test fun earAndNoiseNotificationsUpdateTheirOwnFields() {
        val controller = AirPodsTelemetryController { 2000L }
        val ear = byteArrayOf(4, 0, 4, 0, 6, 0, 0, 1)
        val noise = byteArrayOf(4, 0, 4, 0, 9, 0, 13, 2, 0, 0, 0)

        assertTrue(controller.acceptFramedPacket(ear) is DecodeResult.Event)
        assertEquals(EarDetectionState.IN_EAR, controller.snapshot().earDetection)
        assertTrue(controller.acceptFramedPacket(noise) is DecodeResult.Event)
        assertEquals(NoiseControlMode.NOISE_CANCELLATION, controller.snapshot().noiseControl)
    }

    @Test fun malformedPacketDoesNotOverwriteLastGoodTelemetry() {
        val controller = AirPodsTelemetryController()
        val good = byteArrayOf(4, 0, 4, 0, 6, 0, 0, 1)
        controller.acceptFramedPacket(good)

        val result = controller.acceptFramedPacket(byteArrayOf(1, 2, 3))
        val state = controller.snapshot()

        assertTrue(result is DecodeResult.Ignored)
        assertEquals(EarDetectionState.IN_EAR, state.earDetection)
        assertNotNull(state.lastIgnoredPacket)
    }

    @Test fun observersReceiveInitialAndUpdatedState() {
        val controller = AirPodsTelemetryController()
        val observed = mutableListOf<String>()
        controller.observe { observed.add(it.earDetection.name) }

        controller.acceptFramedPacket(byteArrayOf(4, 0, 4, 0, 6, 0, 0, 1))

        assertEquals(listOf("UNKNOWN", "IN_EAR"), observed)
    }
}
