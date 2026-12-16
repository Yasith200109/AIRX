package com.yasith.airx

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasith.airx.bluetooth.*
import com.yasith.airx.device.BatterySnapshot

class MainActivity : ComponentActivity() {
    private val devices = mutableStateListOf<DiscoveredBluetoothDevice>()
    private val connections = mutableStateListOf<BluetoothConnectionSnapshot>()
    private var status by mutableStateOf("Ready to scan.")
    private var permissionMessage by mutableStateOf<String?>(null)
    private lateinit var discovery: BluetoothDiscoveryManager
    private lateinit var connectionMonitor: BluetoothConnectionMonitor

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.all { it }) {
            permissionMessage = null
            connectionMonitor.start()
            discovery.startScan()
        } else {
            permissionMessage = "AIRX needs Nearby Devices permission to scan Bluetooth accessories."
            status = "Permission not granted."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        discovery = BluetoothDiscoveryManager(this, { found ->
            runOnUiThread { devices.clear(); devices.addAll(found) }
        }, { message -> runOnUiThread { status = message } })
        connectionMonitor = BluetoothConnectionMonitor(this) { snapshot ->
            runOnUiThread {
                connections.removeAll { it.address == snapshot.address }
                connections.add(0, snapshot)
            }
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().padding(22.dp)) {
                        Text("AIRX", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Your AirPods. Unlocked.", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(22.dp))
                        Text("Companion status", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Battery", fontWeight = FontWeight.SemiBold)
                                Text("Left: —    Right: —    Case: —", style = MaterialTheme.typography.bodyMedium)
                                Text(BatterySnapshot().note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                HorizontalDivider()
                                Text("Ear detection: Not available yet")
                                Text("Noise control: Protocol not validated")
                                Text("AIRX will not display invented battery values or claim unverified controls.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text("Bluetooth connection", style = MaterialTheme.typography.titleLarge)
                        if (connections.isEmpty()) {
                            Text("No connection events observed in this session.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            connections.forEach { connection ->
                                Text(
                                    connection.name + if (connection.connected) " · Connected" else " · Disconnected",
                                    color = if (connection.connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(connection.detail, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text("Bluetooth discovery", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        permissionMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = ::requestScanPermissions) { Text("Scan devices") }
                            OutlinedButton(onClick = { discovery.stopScan() }) { Text("Stop") }
                        }
                        Spacer(Modifier.height(16.dp))
                        if (devices.isEmpty()) {
                            Text("No devices discovered yet. Keep your AirPods nearby and scan again.")
                        } else {
                            Text(devices.size.toString() + " device(s)")
                            Spacer(Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier.weight(1f, fill = true),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(devices, key = { it.address }) { device ->
                                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                        Column(Modifier.padding(14.dp)) {
                                            Text(device.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                            Text(when (device.confidence) {
                                                MatchConfidence.APPLE_MANUFACTURER_DATA -> "Apple device signal · AirPods candidate (unverified)"
                                                MatchConfidence.NAME_ONLY -> "Possible AirPods · name match only"
                                                MatchConfidence.NONE -> if (device.isBonded) "Paired Bluetooth device" else "Bluetooth device"
                                            }, color = if (device.isAirPodsCandidate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(if (device.isBonded) "Paired with this phone" else "Nearby", style = MaterialTheme.typography.labelSmall)
                                            Text(device.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(device.address, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("Developed by Yasith Dissanayake", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    private fun requestScanPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        val missing = permissions.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isEmpty()) {
            connectionMonitor.start()
            discovery.startScan()
        } else permissionLauncher.launch(missing.toTypedArray())
    }

    override fun onDestroy() {
        if (::discovery.isInitialized) discovery.close()
        if (::connectionMonitor.isInitialized) connectionMonitor.close()
        super.onDestroy()
    }
}
