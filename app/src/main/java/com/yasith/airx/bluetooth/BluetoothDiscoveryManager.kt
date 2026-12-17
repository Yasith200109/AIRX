package com.yasith.airx.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.Handler
import android.os.Looper

data class DiscoveredBluetoothDevice(
    val address: String, val name: String, val isBonded: Boolean,
    val isAirPodsCandidate: Boolean, val confidence: MatchConfidence, val detail: String,
    val advertisement: String? = null
)

class BluetoothDiscoveryManager(
    context: Context,
    private val onDevicesChanged: (List<DiscoveredBluetoothDevice>) -> Unit,
    private val onStatusChanged: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val adapter: BluetoothAdapter? = appContext.getSystemService(BluetoothManager::class.java)?.adapter
    private val devices = linkedMapOf<String, DiscoveredBluetoothDevice>()
    private val handler = Handler(Looper.getMainLooper())
    private var scanner: BluetoothLeScanner? = null
    private var scanning = false
    private val stopRunnable = Runnable { stopScan("Scan finished.") }

    private val callback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) { addResult(result) }
        override fun onBatchScanResults(results: MutableList<ScanResult>) { results.forEach(::addResult) }
        override fun onScanFailed(errorCode: Int) {
            scanning = false
            handler.removeCallbacks(stopRunnable)
            onStatusChanged("Bluetooth scan failed (code " + errorCode + ").")
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (!hasPermissions()) { onStatusChanged("Bluetooth permissions are required."); return }
        val a = adapter
        if (a == null) { onStatusChanged("This device does not support Bluetooth."); return }
        if (!a.isEnabled) { onStatusChanged("Turn on Bluetooth, then scan again."); return }
        if (scanning) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            appContext.getSystemService(LocationManager::class.java)?.isLocationEnabled == false
        ) { onStatusChanged("Turn on Location, then scan again."); return }
        devices.clear()
        a.bondedDevices.orEmpty().forEach { addDevice(it, true, emptySet()) }
        scanner = a.bluetoothLeScanner
        if (scanner == null) { onStatusChanged("Bluetooth LE scanning is unavailable."); return }
        try {
            scanner?.startScan(null, ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), callback)
            scanning = true
            handler.postDelayed(stopRunnable, 12_000L)
            onStatusChanged("Scanning nearby Bluetooth devices…")
        } catch (_: SecurityException) {
            onStatusChanged("Bluetooth permission was not granted.")
        } catch (_: IllegalStateException) {
            onStatusChanged("Bluetooth scanner is currently unavailable.")
        }
    }

    @SuppressLint("MissingPermission")
    private fun addResult(result: ScanResult) {
        val ids = buildSet {
            result.scanRecord?.manufacturerSpecificData?.let { data ->
                for (i in 0 until data.size()) add(data.keyAt(i))
            }
        }
        val record = result.scanRecord
        val advertisement = buildString {
            append("RSSI ").append(result.rssi).append(" dBm")
            record?.manufacturerSpecificData?.let { data ->
                for (i in 0 until data.size()) {
                    append("\nMfr 0x%04X: ".format(data.keyAt(i)))
                    append(data.valueAt(i).joinToString("") { "%02X".format(it.toInt() and 0xFF) })
                }
            }
            record?.serviceUuids?.forEach { append("\nService ").append(it) }
        }
        addDevice(result.device, false, ids, advertisement)
    }

    @SuppressLint("MissingPermission")
    private fun addDevice(device: BluetoothDevice, bonded: Boolean, ids: Set<Int>, advertisement: String? = null) {
        val name = device.name?.takeIf { it.isNotBlank() } ?: "Unknown Bluetooth device"
        val match = AirPodsIdentifier.identify(name, ids)
        devices[device.address] = DiscoveredBluetoothDevice(
            device.address, name, bonded || devices[device.address]?.isBonded == true,
            match.isCandidate, match.confidence, match.reason, advertisement
        )
        onDevicesChanged(devices.values.sortedWith(
            compareByDescending<DiscoveredBluetoothDevice> { it.isAirPodsCandidate }
                .thenByDescending { it.isBonded }.thenBy { it.name.lowercase() }
        ))
    }

    fun stopScan(message: String = "Scan stopped.") {
        if (scanning) try { scanner?.stopScan(callback) } catch (_: SecurityException) { } catch (_: IllegalStateException) { }
        scanning = false
        handler.removeCallbacks(stopRunnable)
        onStatusChanged(message)
    }

    fun close() { stopScan("Ready to scan.") }

    private fun hasPermissions(): Boolean {
        val required = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION)
        else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        return required.all { appContext.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
    }
}