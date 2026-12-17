package com.yasith.airx.protocol

import com.yasith.airx.device.BatterySnapshot
import com.yasith.airx.device.EarDetectionState
import com.yasith.airx.device.NoiseControlMode

/** Strict read-only decoder for community-documented AAP notification packet shapes. */
object AirPodsProtocolDecoder {
    fun decode(packet: ByteArray): DecodeResult {
        if (packet.size < 6) return DecodeResult.Ignored("Packet is shorter than the AAP header.")
        if (u(packet[0]) != 4 || u(packet[1]) != 0 || u(packet[2]) != 4 || u(packet[3]) != 0)
            return DecodeResult.Ignored("Unrecognized AAP header.")
        return when (u(packet[4]) or (u(packet[5]) shl 8)) {
            0x0004 -> decodeBattery(packet)
            0x0006 -> decodeEarDetection(packet)
            0x0009 -> decodeNoiseControl(packet)
            else -> DecodeResult.Ignored("AAP message type is not handled.")
        }
    }

    private fun decodeBattery(packet: ByteArray): DecodeResult {
        if (packet.size < 7) return DecodeResult.Ignored("Battery message is missing its component count.")
        val count = u(packet[6])
        if (count !in 1..3 || packet.size != 7 + count * 5)
            return DecodeResult.Ignored("Battery component count or packet length is invalid.")
        var left: Int? = null
        var right: Int? = null
        var case: Int? = null
        val statuses = mutableMapOf<BatteryComponent, BatteryComponentStatus>()
        repeat(count) { index ->
            val offset = 7 + index * 5
            val component = when (u(packet[offset])) {
                0x04 -> BatteryComponent.LEFT
                0x02 -> BatteryComponent.RIGHT
                0x08 -> BatteryComponent.CASE
                else -> return DecodeResult.Ignored("Unknown battery component identifier.")
            }
            if (u(packet[offset + 1]) != 1 || u(packet[offset + 4]) != 1)
                return DecodeResult.Ignored("Battery component framing is invalid.")
            val level = u(packet[offset + 2])
            if (level !in 0..100) return DecodeResult.Ignored("Battery percentage is outside 0..100.")
            val status = when (u(packet[offset + 3])) {
                0 -> BatteryComponentStatus.UNKNOWN
                1 -> BatteryComponentStatus.CHARGING
                2 -> BatteryComponentStatus.DISCHARGING
                4 -> BatteryComponentStatus.DISCONNECTED
                else -> return DecodeResult.Ignored("Unknown battery charging status.")
            }
            if (statuses.put(component, status) != null)
                return DecodeResult.Ignored("Duplicate battery component.")
            when (component) {
                BatteryComponent.LEFT -> left = level
                BatteryComponent.RIGHT -> right = level
                BatteryComponent.CASE -> case = level
            }
        }
        return DecodeResult.Event(AirPodsProtocolEvent.Battery(
            BatterySnapshot(left, right, case, source = "AAP notification (experimental)",
                note = "Decoded from a community AAP packet format; validate on this model and firmware."),
            statuses.toMap()
        ))
    }

    private fun decodeEarDetection(packet: ByteArray): DecodeResult {
        if (packet.size != 8) return DecodeResult.Ignored("Ear-detection packet length is invalid.")
        val primary = podState(u(packet[6])) ?: return DecodeResult.Ignored("Unknown primary ear state.")
        val secondary = podState(u(packet[7])) ?: return DecodeResult.Ignored("Unknown secondary ear state.")
        val combined = when {
            primary == PodState.IN_EAR && secondary == PodState.IN_EAR -> EarDetectionState.BOTH_IN_EAR
            primary == PodState.IN_EAR || secondary == PodState.IN_EAR -> EarDetectionState.IN_EAR
            else -> EarDetectionState.OUT_OF_EAR
        }
        return DecodeResult.Event(AirPodsProtocolEvent.EarDetection(combined, primary, secondary))
    }

    private fun decodeNoiseControl(packet: ByteArray): DecodeResult {
        if (packet.size != 11 || u(packet[6]) != 0x0D)
            return DecodeResult.Ignored("Noise-control notification framing is invalid.")
        val mode = when (u(packet[7])) {
            1 -> NoiseControlMode.OFF
            2 -> NoiseControlMode.NOISE_CANCELLATION
            3 -> NoiseControlMode.TRANSPARENCY
            4 -> NoiseControlMode.ADAPTIVE
            else -> return DecodeResult.Ignored("Unknown noise-control mode.")
        }
        if ((8..10).any { u(packet[it]) != 0 })
            return DecodeResult.Ignored("Noise-control reserved bytes are not zero.")
        return DecodeResult.Event(AirPodsProtocolEvent.NoiseControl(mode))
    }

    private fun podState(value: Int): PodState? = when (value) {
        0 -> PodState.IN_EAR
        1 -> PodState.OUT_OF_EAR
        2 -> PodState.IN_CASE
        else -> null
    }
    private fun u(value: Byte): Int = value.toInt() and 0xFF
}

sealed interface DecodeResult {
    data class Event(val value: AirPodsProtocolEvent) : DecodeResult
    data class Ignored(val reason: String) : DecodeResult
}

sealed interface AirPodsProtocolEvent {
    data class Battery(val snapshot: BatterySnapshot,
        val componentStatuses: Map<BatteryComponent, BatteryComponentStatus>) : AirPodsProtocolEvent
    data class EarDetection(val state: EarDetectionState, val primary: PodState,
        val secondary: PodState) : AirPodsProtocolEvent
    data class NoiseControl(val mode: NoiseControlMode) : AirPodsProtocolEvent
}
enum class BatteryComponent { LEFT, RIGHT, CASE }
enum class BatteryComponentStatus { UNKNOWN, CHARGING, DISCHARGING, DISCONNECTED }
enum class PodState { IN_EAR, OUT_OF_EAR, IN_CASE }