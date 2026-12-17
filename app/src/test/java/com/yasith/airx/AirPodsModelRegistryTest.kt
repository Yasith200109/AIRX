package com.yasith.airx

import com.yasith.airx.device.AirPodsModel
import com.yasith.airx.device.AirPodsModelRegistry
import com.yasith.airx.device.ModelMatchConfidence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AirPodsModelRegistryTest {
    @Test fun recognizesAllNamedModelFamiliesAsNameHints() {
        val cases = mapOf(
            "AirPods 1" to AirPodsModel.AIRPODS_1,
            "AirPods 2" to AirPodsModel.AIRPODS_2,
            "AirPods 3" to AirPodsModel.AIRPODS_3,
            "AirPods 4" to AirPodsModel.AIRPODS_4,
            "AirPods 4 ANC" to AirPodsModel.AIRPODS_4_ANC,
            "AirPods Pro 1" to AirPodsModel.AIRPODS_PRO_1,
            "AirPods Pro 2" to AirPodsModel.AIRPODS_PRO_2,
            "AirPods Pro 3" to AirPodsModel.AIRPODS_PRO_3,
            "AirPods Max" to AirPodsModel.AIRPODS_MAX_1,
            "AirPods Max 2" to AirPodsModel.AIRPODS_MAX_2
        )

        cases.forEach { (name, expected) ->
            val result = AirPodsModelRegistry.resolveBluetoothName(name)
            assertEquals(name, expected, result.model)
            assertEquals(name, ModelMatchConfidence.NAME_ALIAS, result.confidence)
        }
    }

    @Test fun handlesDecoratedNamesAndCaseDifferences() {
        val result = AirPodsModelRegistry.resolveBluetoothName("Yasith's AIRPODS PRO 3")
        assertEquals(AirPodsModel.AIRPODS_PRO_3, result.model)
        assertEquals(ModelMatchConfidence.NAME_ALIAS, result.confidence)
    }

    @Test fun genericOrUnknownNamesDoNotGuessGeneration() {
        listOf(null, "", "AirPods", "AirPods Pro", "My Bluetooth Headset").forEach { name ->
            assertEquals(AirPodsModel.UNKNOWN, AirPodsModelRegistry.resolveBluetoothName(name).model)
        }
    }

    @Test fun modelAliasEvidenceAlwaysWarnsThatIdentityIsUnverified() {
        val result = AirPodsModelRegistry.resolveBluetoothName("AirPods Pro 2")
        assertTrue(result.evidence.contains("not verified"))
    }
}
