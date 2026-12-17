package com.yasith.airx.protocol

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.os.Build
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Public-API transport for Bluetooth LE Credit-Based L2CAP (CoC).
 *
 * This is deliberately NOT labelled as Apple's AAP Classic L2CAP transport:
 * Android's public createL2capChannel API is LE-only and requires a dynamic
 * PSM supplied by the remote peer. It cannot open the community-researched
 * Classic AAP PSM (0x1001).
 *
 * Incoming callbacks are raw stream chunks, not framed AAP messages. A
 * protocol-specific framing layer must be added only after capture validation.
 */
class AndroidLeCocTransport(
    private val adapter: BluetoothAdapter?,
    private val remotePsm: Int,
    private val io: ExecutorService = Executors.newCachedThreadPool()
) : AccessoryTransport {

    @Volatile private var socket: BluetoothSocket? = null
    @Volatile private var listener: TransportListener? = null
    @Volatile private var connected = false

    override fun setListener(listener: TransportListener?) {
        this.listener = listener
    }

    override suspend fun connect(deviceAddress: String): TransportResult = suspendCoroutine { continuation ->
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            continuation.resume(TransportResult.Failure("LE L2CAP CoC requires Android 10 (API 29) or newer."))
            return@suspendCoroutine
        }
        if (adapter == null) {
            continuation.resume(TransportResult.Failure("Bluetooth adapter is unavailable."))
            return@suspendCoroutine
        }
        if (remotePsm !in MIN_DYNAMIC_PSM..MAX_DYNAMIC_PSM) {
            continuation.resume(TransportResult.Failure("A valid remote dynamic LE PSM (0x80–0xFF) is required."))
            return@suspendCoroutine
        }
        if (connected) {
            continuation.resume(TransportResult.Failure("Transport is already connected."))
            return@suspendCoroutine
        }

        io.execute {
            var candidate: BluetoothSocket? = null
            var resultDelivered = false
            try {
                val device: BluetoothDevice = adapter.getRemoteDevice(deviceAddress)
                candidate = device.createL2capChannel(remotePsm)
                candidate.connect()
                socket = candidate
                connected = true
                resultDelivered = true
                continuation.resume(TransportResult.Success)
                readLoop(candidate)
            } catch (error: Exception) {
                try { candidate?.close() } catch (_: IOException) { }
                connected = false
                if (resultDelivered) {
                    listener?.onDisconnected(error)
                } else {
                    val message = if (error is SecurityException) {
                        "Bluetooth connect permission is missing."
                    } else {
                        "LE L2CAP CoC connection failed: " + (error.message ?: error.javaClass.simpleName)
                    }
                    continuation.resume(TransportResult.Failure(message, error))
                }
            }
        }
    }

    private fun readLoop(activeSocket: BluetoothSocket) {
        val buffer = ByteArray(1024)
        try {
            val input = activeSocket.inputStream
            while (connected && activeSocket.isConnected) {
                val count = input.read(buffer)
                if (count < 0) break
                if (count > 0) listener?.onPayload(buffer.copyOf(count))
            }
        } catch (error: Exception) {
            if (connected) listener?.onDisconnected(error)
        } finally {
            connected = false
            if (socket === activeSocket) socket = null
            try { activeSocket.close() } catch (_: IOException) { }
            listener?.onDisconnected(null)
        }
    }

    override suspend fun write(payload: ByteArray): TransportResult = suspendCoroutine { continuation ->
        val activeSocket = socket
        if (!connected || activeSocket == null || !activeSocket.isConnected) {
            continuation.resume(TransportResult.Failure("LE L2CAP CoC is not connected."))
            return@suspendCoroutine
        }
        io.execute {
            try {
                activeSocket.outputStream.write(payload)
                activeSocket.outputStream.flush()
                continuation.resume(TransportResult.Success)
            } catch (error: Exception) {
                continuation.resume(TransportResult.Failure("LE L2CAP CoC write failed: " + (error.message ?: error.javaClass.simpleName), error))
            }
        }
    }

    override suspend fun disconnect() {
        connected = false
        val activeSocket = socket
        socket = null
        try {
            activeSocket?.close()
        } catch (_: IOException) {
        }
    }

    companion object {
        private const val MIN_DYNAMIC_PSM = 0x80
        private const val MAX_DYNAMIC_PSM = 0xFF
    }
}
