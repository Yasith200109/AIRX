package com.yasith.airx.bluetooth

enum class MatchConfidence { APPLE_MANUFACTURER_DATA, NAME_ONLY, NONE }
data class AirPodsMatch(val isCandidate: Boolean, val confidence: MatchConfidence, val reason: String)

object AirPodsIdentifier {
    private const val APPLE_COMPANY_ID = 0x004C
    fun identify(name: String?, manufacturerIds: Set<Int>): AirPodsMatch {
        if (APPLE_COMPANY_ID in manufacturerIds) return AirPodsMatch(
            true, MatchConfidence.APPLE_MANUFACTURER_DATA,
            "Apple manufacturer data detected; exact product is unverified."
        )
        if (name.orEmpty().lowercase().contains("airpods")) return AirPodsMatch(
            true, MatchConfidence.NAME_ONLY, "Bluetooth name resembles AirPods; identity is unverified."
        )
        return AirPodsMatch(false, MatchConfidence.NONE, "No AirPods indicators found.")
    }
}