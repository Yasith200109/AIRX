package com.yasith.airx.device

enum class CapabilityFeature { BATTERY_REPORTING, EAR_DETECTION, NOISE_CONTROL, ADAPTIVE_AUDIO, HEAD_GESTURES }

enum class HardwareSupport { PRESENT, ABSENT, UNKNOWN }
enum class CapabilityAvailability { VERIFIED, EXPERIMENTAL, BLOCKED, NOT_TESTED }

data class DeviceCapability(
    val hardware: HardwareSupport,
    val availability: CapabilityAvailability,
    val note: String
)

object DeviceCapabilityResolver {
    fun resolve(model: AirPodsModel): Map<CapabilityFeature, DeviceCapability> {
        val hasAnc = model.hasActiveNoiseControlHardware
        return mapOf(
            CapabilityFeature.BATTERY_REPORTING to DeviceCapability(
                HardwareSupport.PRESENT, CapabilityAvailability.EXPERIMENTAL,
                "Battery data may be observable through BLE or accessory protocol; not validated by AIRX."
            ),
            CapabilityFeature.EAR_DETECTION to DeviceCapability(
                HardwareSupport.PRESENT, CapabilityAvailability.EXPERIMENTAL,
                "Wear-state reporting is protocol/device dependent and not validated by AIRX."
            ),
            CapabilityFeature.NOISE_CONTROL to DeviceCapability(
                if (hasAnc) HardwareSupport.PRESENT else if (model == AirPodsModel.UNKNOWN) HardwareSupport.UNKNOWN else HardwareSupport.ABSENT,
                when (model) {
                    AirPodsModel.UNKNOWN -> CapabilityAvailability.NOT_TESTED
                    else -> if (hasAnc) CapabilityAvailability.EXPERIMENTAL else CapabilityAvailability.BLOCKED
                },
                if (hasAnc) "Hardware supports noise control; Android command path remains experimental."
                else "This model family has no ANC/noise-control hardware, or the model is not identified."
            ),
            CapabilityFeature.ADAPTIVE_AUDIO to DeviceCapability(
                if (model == AirPodsModel.AIRPODS_PRO_2 || model == AirPodsModel.AIRPODS_PRO_3 || model == AirPodsModel.AIRPODS_4_ANC) HardwareSupport.PRESENT else HardwareSupport.UNKNOWN,
                CapabilityAvailability.NOT_TESTED,
                "Model and firmware-specific support must be verified on-device."
            ),
            CapabilityFeature.HEAD_GESTURES to DeviceCapability(
                HardwareSupport.UNKNOWN, CapabilityAvailability.NOT_TESTED,
                "Requires model/firmware-specific protocol evidence and physical-device validation."
            )
        )
    }
}
