package com.yasith.airx.device

/**
 * Evidence level for a model/firmware protocol profile.
 * COMMUNITY_REFERENCE is useful for decoder fixtures only; it is not live-device validation.
 */
enum class ProtocolEvidenceLevel {
    NONE,
    COMMUNITY_REFERENCE,
    DEVICE_CAPTURED,
    DEVICE_VERIFIED
}

data class AirPodsProtocolProfile(
    val model: AirPodsModel,
    val firmwareVersion: String,
    val evidenceLevel: ProtocolEvidenceLevel,
    val supportedNotificationTypes: Set<Int>,
    val sourceNote: String
)

/**
 * Exact-match registry. Unknown firmware deliberately receives no inherited profile.
 * Add DEVICE_CAPTURED / DEVICE_VERIFIED entries only with reproducible hardware evidence.
 */
object AirPodsProtocolProfileRegistry {
    private val profiles = listOf(
        AirPodsProtocolProfile(
            model = AirPodsModel.AIRPODS_PRO_2,
            firmwareVersion = "7A305",
            evidenceLevel = ProtocolEvidenceLevel.COMMUNITY_REFERENCE,
            supportedNotificationTypes = setOf(0x0004, 0x0006, 0x0009),
            sourceNote = "Community AAP definitions reference AirPods Pro 2 USB-C, firmware 7A305; not validated on AIRX hardware."
        )
    )

    fun find(model: AirPodsModel, firmwareVersion: String?): AirPodsProtocolProfile? {
        val firmware = firmwareVersion?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return profiles.firstOrNull {
            it.model == model && it.firmwareVersion.equals(firmware, ignoreCase = true)
        }
    }

    fun profilesFor(model: AirPodsModel): List<AirPodsProtocolProfile> =
        profiles.filter { it.model == model }
}
