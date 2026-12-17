package com.yasith.airx.protocol

import com.yasith.airx.device.BatterySnapshot
import com.yasith.airx.device.EarDetectionState
import com.yasith.airx.device.NoiseControlMode
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Applies only complete, externally framed AAP packets to companion state.
 *
 * The transport layer currently emits raw stream chunks. Do not pass those
 * chunks here until a model/firmware-validated packet framer is available.
 */
data class AirPodsTelemetryState(
    val battery: BatterySnapshot = BatterySnapshot(),
    val earDetection: EarDetectionState = EarDetectionState.UNKNOWN,
    val noiseControl: NoiseControlMode = NoiseControlMode.UNKNOWN,
    val lastIgnoredPacket: String? = null,
    val lastUpdatedAtMillis: Long? = null,
    val source: String = "Waiting for verified AAP telemetry"
)

class AirPodsTelemetryController(
    private val clock: () -> Long = System::currentTimeMillis
) {
    @Volatile private var current = AirPodsTelemetryState()
    private val observers = CopyOnWriteArrayList<(AirPodsTelemetryState) -> Unit>()

    fun snapshot(): AirPodsTelemetryState = current

    fun observe(observer: (AirPodsTelemetryState) -> Unit) {
        observers.add(observer)
        observer(current)
    }

    fun removeObserver(observer: (AirPodsTelemetryState) -> Unit) {
        observers.remove(observer)
    }

    /** Accepts one complete AAP packet, not an arbitrary BLE/L2CAP stream chunk. */
    fun acceptFramedPacket(packet: ByteArray): DecodeResult {
        val result = AirPodsProtocolDecoder.decode(packet)
        val next = synchronized(this) {
            when (result) {
                is DecodeResult.Ignored -> current.copy(lastIgnoredPacket = result.reason)
                is DecodeResult.Event -> when (val event = result.value) {
                    is AirPodsProtocolEvent.Battery -> current.copy(
                        battery = event.snapshot,
                        lastIgnoredPacket = null,
                        lastUpdatedAtMillis = clock(),
                        source = event.snapshot.source
                    )
                    is AirPodsProtocolEvent.EarDetection -> current.copy(
                        earDetection = event.state,
                        lastIgnoredPacket = null,
                        lastUpdatedAtMillis = clock(),
                        source = "AAP notification (experimental)"
                    )
                    is AirPodsProtocolEvent.NoiseControl -> current.copy(
                        noiseControl = event.mode,
                        lastIgnoredPacket = null,
                        lastUpdatedAtMillis = clock(),
                        source = "AAP notification (experimental)"
                    )
                }
            }.also { current = it }
        }
        observers.forEach { it(next) }
        return result
    }
}
