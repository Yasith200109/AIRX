package com.yasith.airx

import com.yasith.airx.device.AirPodsModel
import com.yasith.airx.device.AirPodsProtocolProfileRegistry
import com.yasith.airx.device.ProtocolEvidenceLevel
import org.junit.Assert.*
import org.junit.Test

class AirPodsProtocolProfileRegistryTest {
    @Test fun onlyExactDocumentedModelAndFirmwareGetsCommunityProfile() {
        val profile = AirPodsProtocolProfileRegistry.find(AirPodsModel.AIRPODS_PRO_2, "7A305")
        assertNotNull(profile)
        assertEquals(ProtocolEvidenceLevel.COMMUNITY_REFERENCE, profile!!.evidenceLevel)
        assertEquals(setOf(0x0004, 0x0006, 0x0009), profile.supportedNotificationTypes)
    }

    @Test fun firmwareMatchingIsCaseInsensitiveAndWhitespaceTolerant() {
        assertNotNull(AirPodsProtocolProfileRegistry.find(AirPodsModel.AIRPODS_PRO_2, " 7a305 "))
    }

    @Test fun unknownFirmwareNeverInheritsAProfile() {
        assertNull(AirPodsProtocolProfileRegistry.find(AirPodsModel.AIRPODS_PRO_2, "unknown"))
        assertNull(AirPodsProtocolProfileRegistry.find(AirPodsModel.AIRPODS_PRO_3, "7A305"))
        assertNull(AirPodsProtocolProfileRegistry.find(AirPodsModel.AIRPODS_PRO_2, null))
    }

    @Test fun registryCanListProfilesWithoutImplyingLiveSupport() {
        val profiles = AirPodsProtocolProfileRegistry.profilesFor(AirPodsModel.AIRPODS_PRO_2)
        assertEquals(1, profiles.size)
        assertEquals(ProtocolEvidenceLevel.COMMUNITY_REFERENCE, profiles.single().evidenceLevel)
    }
}
