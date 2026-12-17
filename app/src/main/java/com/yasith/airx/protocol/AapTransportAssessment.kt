package com.yasith.airx.protocol

/**
 * Keeps Android's supported LE CoC transport separate from the Classic
 * L2CAP channel described by community AAP reverse-engineering references.
 */
object AapTransportAssessment {
    fun assess(sdkInt: Int, discoveredLePsm: Int?): List<ChannelAssessment> {
        val classicAap = ChannelAssessment(
            channel = AccessoryChannel.AAP_L2CAP,
            availability = ChannelAvailability.PLATFORM_RESTRICTED,
            notes = "Android public SDK does not expose a general outbound Classic L2CAP socket. The community AAP PSM reference is not an LE CoC PSM."
        )
        val leCoc = when {
            sdkInt < 29 -> ChannelAssessment(
                AccessoryChannel.LE_L2CAP_COC,
                ChannelAvailability.PLATFORM_RESTRICTED,
                "Android LE L2CAP CoC socket APIs require API 29 or newer."
            )
            discoveredLePsm == null -> ChannelAssessment(
                AccessoryChannel.LE_L2CAP_COC,
                ChannelAvailability.RESEARCH_REQUIRED,
                "A remote dynamic LE PSM must be discovered from the accessory; it must not be guessed."
            )
            discoveredLePsm !in 0x80..0xFF -> ChannelAssessment(
                AccessoryChannel.LE_L2CAP_COC,
                ChannelAvailability.RESEARCH_REQUIRED,
                "The supplied PSM is outside the dynamic LE CoC PSM range."
            )
            else -> ChannelAssessment(
                AccessoryChannel.LE_L2CAP_COC,
                ChannelAvailability.AVAILABLE,
                "Android public LE CoC socket API is available for this dynamic PSM; this does not establish AAP compatibility."
            )
        }
        return listOf(classicAap, leCoc)
    }
}
