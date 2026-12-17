package com.yasith.airx.protocol

/**
 * Transport boundary only. Implementations must use documented/public Android APIs where possible.
 * No proprietary packet format or authentication bypass is implemented in this phase.
 */
interface AccessoryTransport {
    suspend fun connect(deviceAddress: String): TransportResult
    suspend fun write(payload: ByteArray): TransportResult
    fun setListener(listener: TransportListener?)
    suspend fun disconnect()
}

interface TransportListener {
    fun onPayload(payload: ByteArray)
    fun onDisconnected(cause: Throwable? = null)
}

sealed interface TransportResult {
    data object Success : TransportResult
    data class Failure(val reason: String, val cause: Throwable? = null) : TransportResult
}

enum class AccessoryChannel {
    BLE_ADVERTISEMENT,
    CLASSIC_BLUETOOTH,
    AAP_L2CAP,
    LE_L2CAP_COC
}

/** Describes a channel's implementation state; declaring a channel does not imply it is usable. */
data class ChannelAssessment(
    val channel: AccessoryChannel,
    val availability: ChannelAvailability,
    val notes: String
)

enum class ChannelAvailability { AVAILABLE, RESEARCH_REQUIRED, PLATFORM_RESTRICTED, NOT_IMPLEMENTED }
