package com.yasith.airx.device

/** Values are nullable because Android does not expose a universal AirPods battery API. */
data class BatterySnapshot(
    val leftPercent: Int? = null,
    val rightPercent: Int? = null,
    val casePercent: Int? = null,
    val source: String = "Unavailable",
    val note: String = "This Android device has not exposed verified AirPods battery data to AIRX."
) {
    init {
        require(listOf(leftPercent, rightPercent, casePercent).all { it == null || it in 0..100 })
    }

    val hasAnyReading: Boolean
        get() = leftPercent != null || rightPercent != null || casePercent != null
}

enum class EarDetectionState { IN_EAR, OUT_OF_EAR, BOTH_IN_EAR, UNKNOWN }
enum class NoiseControlMode { OFF, NOISE_CANCELLATION, TRANSPARENCY, ADAPTIVE, UNKNOWN }

data class CompanionFeatureStatus(
    val battery: BatterySnapshot = BatterySnapshot(),
    val earDetection: EarDetectionState = EarDetectionState.UNKNOWN,
    val noiseControl: NoiseControlMode = NoiseControlMode.UNKNOWN,
    val explanation: String = "Protocol decoding and physical-device validation are still required."
)
