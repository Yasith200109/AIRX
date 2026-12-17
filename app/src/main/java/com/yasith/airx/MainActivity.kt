package com.yasith.airx

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasith.airx.bluetooth.*
import com.yasith.airx.device.LastConnectedDevice
import com.yasith.airx.device.LastConnectedStore
import com.yasith.airx.notification.AirXNotificationManager
import com.yasith.airx.protocol.AirPodsTelemetryController
import com.yasith.airx.protocol.AirPodsTelemetryState
import com.yasith.airx.device.EarDetectionState
import com.yasith.airx.device.NoiseControlMode
import java.text.DateFormat
import java.util.Date

private val AirxBackground = androidx.compose.ui.graphics.Color(0xFF080B12)
private val AirxSurface = androidx.compose.ui.graphics.Color(0xFF131A26)
private val AirxSurfaceRaised = androidx.compose.ui.graphics.Color(0xFF1A2433)
private val AirxAccent = androidx.compose.ui.graphics.Color(0xFF8B9CFF)
private val AirxMint = androidx.compose.ui.graphics.Color(0xFF71E0C0)
private val AirxMuted = androidx.compose.ui.graphics.Color(0xFF9AA8BC)

class MainActivity : ComponentActivity() {
    private val devices = mutableStateListOf<DiscoveredBluetoothDevice>()
    private val connections = mutableStateListOf<BluetoothConnectionSnapshot>()
    private var status by mutableStateOf("Ready when you are.")
    private var permissionMessage by mutableStateOf<String?>(null)
    private var lastConnected by mutableStateOf<LastConnectedDevice?>(null)
    private val telemetryController = AirPodsTelemetryController()
    private var telemetry by mutableStateOf(AirPodsTelemetryState())
    private lateinit var discovery: BluetoothDiscoveryManager
    private lateinit var connectionMonitor: BluetoothConnectionMonitor
    private lateinit var lastConnectedStore: LastConnectedStore
    private lateinit var notifications: AirXNotificationManager

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.all { it }) {
            permissionMessage = null
            connectionMonitor.start()
            discovery.startScan()
        } else {
            permissionMessage = "Allow Nearby devices and Precise location to scan Bluetooth accessories."
            status = "Permission not granted."
        }
    }
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            status = if (granted) "Connection notifications enabled." else "Notifications remain disabled."
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lastConnectedStore = LastConnectedStore(this)
        lastConnected = lastConnectedStore.read()
        telemetryController.observe { snapshot -> runOnUiThread { telemetry = snapshot } }
        notifications = AirXNotificationManager(this)
        discovery = BluetoothDiscoveryManager(this, { found ->
            runOnUiThread { devices.clear(); devices.addAll(found) }
        }, { message -> runOnUiThread { status = message } })
        connectionMonitor = BluetoothConnectionMonitor(this) { snapshot ->
            runOnUiThread {
                connections.removeAll { it.address == snapshot.address }
                connections.add(0, snapshot)
                if (snapshot.connected) {
                    lastConnectedStore.save(snapshot.name)
                    lastConnected = lastConnectedStore.read()
                }
                notifications.showConnection(snapshot.name, snapshot.connected)
            }
        }
        setContent {
            val scheme = darkColorScheme(
                primary = AirxAccent,
                secondary = AirxMint,
                background = AirxBackground,
                surface = AirxSurface,
                surfaceVariant = AirxSurfaceRaised,
                onBackground = androidx.compose.ui.graphics.Color(0xFFF3F6FC),
                onSurface = androidx.compose.ui.graphics.Color(0xFFF3F6FC),
                onSurfaceVariant = AirxMuted
            )
            MaterialTheme(colorScheme = scheme) {
                Surface(Modifier.fillMaxSize(), color = AirxBackground) {
                    AirxDashboard(
                        telemetry = telemetry,
                        lastConnected = lastConnected,
                        connections = connections.toList(),
                        devices = devices.toList(),
                        status = status,
                        permissionMessage = permissionMessage,
                        onScan = ::requestScanPermissions,
                        onStop = { discovery.stopScan() },
                        onNotifications = ::requestNotificationPermission
                    )
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                status = "Connection notifications are enabled."
            } else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else status = "Connection notifications are available on this Android version."
    }

    private fun requestScanPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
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

@Composable
private fun AirxDashboard(
    telemetry: AirPodsTelemetryState,
    lastConnected: LastConnectedDevice?,
    connections: List<BluetoothConnectionSnapshot>,
    devices: List<DiscoveredBluetoothDevice>,
    status: String,
    permissionMessage: String?,
    onScan: () -> Unit,
    onStop: () -> Unit,
    onNotifications: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(AirxBackground, androidx.compose.ui.graphics.Color(0xFF0D1421), AirxBackground))
        ).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("AIRX", fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp, color = AirxAccent)
                Text("Your AirPods. Unlocked.", style = MaterialTheme.typography.labelLarge, color = AirxMuted)
            }
            Surface(color = AirxSurfaceRaised, shape = RoundedCornerShape(50.dp)) {
                Text("BETA  ·  ANDROID", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelSmall, color = AirxMint)
            }
        }

        Column(
            Modifier.fillMaxWidth().background(
                Brush.linearGradient(listOf(androidx.compose.ui.graphics.Color(0xFF202D49), androidx.compose.ui.graphics.Color(0xFF17202F), AirxSurface))
            ).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("YOUR COMPANION", style = MaterialTheme.typography.labelSmall, color = AirxMint, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Stay in sync.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Connect your AirPods to explore available insights.", color = AirxMuted, style = MaterialTheme.typography.bodySmall)
                }
                Text("◉", fontSize = 42.sp, color = AirxAccent)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill("Bluetooth", "Ready")
                StatusPill("Live data", if (telemetry.battery.hasAnyReading) "Receiving" else "Waiting")
            }
        }

        SectionHeading("DEVICE STATUS", "Live companion overview")
        Column(Modifier.fillMaxWidth().background(AirxSurface, RoundedCornerShape(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Battery levels", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(if (telemetry.battery.hasAnyReading) "LIVE" else "NOT CONNECTED", style = MaterialTheme.typography.labelSmall, color = if (telemetry.battery.hasAnyReading) AirxMint else AirxMuted)
            }
            BatteryMeter("Left earbud", telemetry.battery.leftPercent)
            BatteryMeter("Right earbud", telemetry.battery.rightPercent)
            BatteryMeter("Charging case", telemetry.battery.casePercent)
            Text(if (telemetry.battery.hasAnyReading) telemetry.battery.source else "Battery readings appear when a verified data source is connected.", style = MaterialTheme.typography.labelSmall, color = AirxMuted)
            HorizontalDivider(color = AirxSurfaceRaised)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoTile("EAR DETECTION", telemetry.earDetection.displayLabel(), Modifier.weight(1f))
                InfoTile("NOISE CONTROL", telemetry.noiseControl.displayLabel(), Modifier.weight(1f))
            }
            Text("Status controls are read-only. Unsupported or unverified features stay unavailable.", style = MaterialTheme.typography.labelSmall, color = AirxMuted)
            telemetry.lastIgnoredPacket?.let { Text("Packet ignored: $it", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall) }
        }

        SectionHeading("RECENT DEVICE", "Connection history")
        Column(Modifier.fillMaxWidth().background(AirxSurface, RoundedCornerShape(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(lastConnected?.name ?: "No recent device", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(lastConnected?.let { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it.timestampMillis)) }
                ?: "Your last Bluetooth connection will appear here.", style = MaterialTheme.typography.bodySmall, color = AirxMuted)
            if (connections.isNotEmpty()) {
                HorizontalDivider(color = AirxSurfaceRaised)
                connections.take(3).forEach {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(it.name, style = MaterialTheme.typography.bodySmall)
                        Text(if (it.connected) "Connected" else "Disconnected", color = if (it.connected) AirxMint else AirxMuted, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        SectionHeading("DISCOVER", "Find nearby Bluetooth devices")
        Column(Modifier.fillMaxWidth().background(AirxSurface, RoundedCornerShape(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(status, style = MaterialTheme.typography.bodySmall, color = AirxMuted)
            permissionMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onScan, modifier = Modifier.weight(1f)) { Text("Scan devices") }
                OutlinedButton(onClick = onStop) { Text("Stop") }
            }
            if (devices.isEmpty()) {
                Text("No devices discovered yet. Keep your AirPods nearby and start a scan.", color = AirxMuted, style = MaterialTheme.typography.bodySmall)
            } else {
                Text("${devices.size} device(s) found", style = MaterialTheme.typography.labelMedium, color = AirxMint)
                devices.forEach { device ->
                    Column(Modifier.fillMaxWidth().background(AirxSurfaceRaised, RoundedCornerShape(14.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(device.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(if (device.isBonded) "PAIRED" else "NEARBY", style = MaterialTheme.typography.labelSmall, color = AirxMuted)
                        }
                        Text(when (device.confidence) {
                            MatchConfidence.APPLE_MANUFACTURER_DATA -> "Apple device signal · AirPods candidate (unverified)"
                            MatchConfidence.NAME_ONLY -> "Possible AirPods · name match only"
                            MatchConfidence.NONE -> if (device.isBonded) "Paired Bluetooth device" else "Bluetooth device"
                        }, color = if (device.isAirPodsCandidate) AirxMint else AirxMuted, style = MaterialTheme.typography.bodySmall)
                        Text(device.detail, color = AirxMuted, style = MaterialTheme.typography.labelSmall)
                        device.advertisement?.let { Text(it, color = AirxMuted, style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }

        OutlinedButton(onClick = onNotifications, modifier = Modifier.fillMaxWidth()) { Text("Enable connection notifications") }
        Text("AIRX Companion  •  Developed by Yasith Dissanayake", Modifier.fillMaxWidth().padding(vertical = 8.dp), style = MaterialTheme.typography.labelSmall, color = AirxMuted)
    }
}

@Composable
private fun SectionHeading(eyebrow: String, title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(eyebrow, style = MaterialTheme.typography.labelSmall, color = AirxMint, letterSpacing = 1.4.sp)
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StatusPill(label: String, value: String) {
    Surface(color = AirxSurfaceRaised, shape = RoundedCornerShape(50.dp)) {
        Row(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = AirxMuted)
            Text(value, style = MaterialTheme.typography.labelSmall, color = AirxMint, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun BatteryMeter(label: String, percent: Int?) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = AirxMuted)
            Text(percent?.let { "$it%" } ?: "—", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        LinearProgressIndicator(
            progress = { (percent ?: 0).coerceIn(0, 100) / 100f },
            modifier = Modifier.fillMaxWidth().height(7.dp),
            color = AirxMint,
            trackColor = AirxSurfaceRaised
        )
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(AirxSurfaceRaised, RoundedCornerShape(14.dp)).padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = AirxMuted)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

private fun EarDetectionState.displayLabel(): String = when (this) {
    EarDetectionState.IN_EAR -> "One earbud in ear"
    EarDetectionState.OUT_OF_EAR -> "Out of ear"
    EarDetectionState.BOTH_IN_EAR -> "Both earbuds in ear"
    EarDetectionState.UNKNOWN -> "Waiting for data"
}

private fun NoiseControlMode.displayLabel(): String = when (this) {
    NoiseControlMode.OFF -> "Off"
    NoiseControlMode.NOISE_CANCELLATION -> "Noise Cancellation"
    NoiseControlMode.TRANSPARENCY -> "Transparency"
    NoiseControlMode.ADAPTIVE -> "Adaptive"
    NoiseControlMode.UNKNOWN -> "Waiting for data"
}
