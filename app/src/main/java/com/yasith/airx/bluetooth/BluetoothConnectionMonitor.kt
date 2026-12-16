package com.yasith.airx.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

data class BluetoothConnectionSnapshot(
    val address: String,
    val name: String,
    val connected: Boolean,
    val detail: String
)

/**
 * Tracks Android's public ACL connection broadcasts. This is transport-level
 * connectivity only; it does not claim that the AirPods companion protocol is active.
 */
class BluetoothConnectionMonitor(
    context: Context,
    private val onChanged: (BluetoothConnectionSnapshot) -> Unit
) {
    private val appContext = context.applicationContext
    private var registered = false
    private val states = linkedMapOf<String, BluetoothConnectionSnapshot>()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            val device = getBluetoothDevice(intent) ?: return
            val connected = action == BluetoothDevice.ACTION_ACL_CONNECTED
            val snapshot = try {
                @SuppressLint("MissingPermission")
                val deviceName = device.name?.takeIf { it.isNotBlank() } ?: "Bluetooth device"
                BluetoothConnectionSnapshot(
                    address = device.address,
                    name = deviceName,
                    connected = connected,
                    detail = if (connected) "Android reports an active Bluetooth ACL link."
                    else "Android reports that the Bluetooth ACL link disconnected."
                )
            } catch (_: SecurityException) {
                BluetoothConnectionSnapshot(
                    address = device.address,
                    name = "Bluetooth device",
                    connected = connected,
                    detail = "Connection state changed; device name permission unavailable."
                )
            }
            states[snapshot.address] = snapshot
            onChanged(snapshot)
        }
    }

    fun start() {
        if (registered || !hasConnectPermission()) return
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        }
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                appContext.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                appContext.registerReceiver(receiver, filter)
            }
            registered = true
        } catch (_: SecurityException) {
            registered = false
        }
    }

    fun current(): List<BluetoothConnectionSnapshot> = states.values.toList()

    fun close() {
        if (!registered) return
        try { appContext.unregisterReceiver(receiver) } catch (_: IllegalArgumentException) { }
        registered = false
    }

    private fun hasConnectPermission(): Boolean =
        Build.VERSION.SDK_INT < 31 ||
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    @Suppress("DEPRECATION")
    private fun getBluetoothDevice(intent: Intent): BluetoothDevice? =
        if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        else intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
}
