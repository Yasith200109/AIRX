package com.yasith.airx

import com.yasith.airx.device.*
import org.junit.Assert.*
import org.junit.Test

class DeviceCapabilityResolverTest {
    @Test fun standardAirPodsDoNotExposeNoiseControl() {
        val result = DeviceCapabilityResolver.resolve(AirPodsModel.AIRPODS_3)
        assertEquals(HardwareSupport.ABSENT, result.getValue(CapabilityFeature.NOISE_CONTROL).hardware)
        assertEquals(CapabilityAvailability.BLOCKED, result.getValue(CapabilityFeature.NOISE_CONTROL).availability)
    }

    @Test fun proModelHasNoiseControlHardwareButNotVerifiedAndroidControl() {
        val result = DeviceCapabilityResolver.resolve(AirPodsModel.AIRPODS_PRO_3)
        val noise = result.getValue(CapabilityFeature.NOISE_CONTROL)
        assertEquals(HardwareSupport.PRESENT, noise.hardware)
        assertEquals(CapabilityAvailability.EXPERIMENTAL, noise.availability)
    }

    @Test fun unknownModelDoesNotAssumeHardwareCapabilities() {
        val result = DeviceCapabilityResolver.resolve(AirPodsModel.UNKNOWN)
        val noise = result.getValue(CapabilityFeature.NOISE_CONTROL)
        assertEquals(HardwareSupport.UNKNOWN, noise.hardware)
        assertEquals(CapabilityAvailability.NOT_TESTED, noise.availability)
    }

    @Test fun modelRegistryRecognizesProThreeAliasAsUnverifiedNameMatch() {
        val result = AirPodsModelRegistry.resolveBluetoothName("Yasith's AirPods Pro 3")
        assertEquals(AirPodsModel.AIRPODS_PRO_3, result.model)
        assertEquals(ModelMatchConfidence.NAME_ALIAS, result.confidence)
    }
}
