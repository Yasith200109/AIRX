# Bluetooth and Accessory Protocol Research

## Research objective
Determine which AirPods functions a third-party Android application can access, separating standard Bluetooth behavior from Apple-specific accessory behavior. Protocol-dependent features remain experimental until AIRX has reproducible packet evidence and physical-device tests.

## Findings from public research

### 1. Bluetooth Low Energy advertisements
- Android exposes BLE scan results through public Bluetooth LE APIs, subject to runtime permissions and OS behavior.
- Apple manufacturer data uses Bluetooth company identifier 0x004C. This identifies Apple's manufacturer-data namespace; it does **not** uniquely identify AirPods or a specific model.
- Community protocol research reports battery and wear-state information in AirPods BLE advertisements. AIRX has not yet implemented or validated a model-independent decoder for these fields.
- BLE advertisements remain a promising research path for battery and wear-state features.

### 2. Apple Accessory Protocol (AAP)
- Public reverse-engineering projects document an accessory protocol used for richer AirPods controls and notifications.
- Community implementations report an L2CAP channel commonly documented as PSM 0x1001 for AAP communication. This is reverse-engineered behavior, not a stable Android SDK contract.
- Android's public BluetoothDevice.createL2capChannel(int) API creates an LE Credit-Based L2CAP CoC socket only. It requires a remote dynamic LE PSM and is not a general Classic Bluetooth L2CAP socket.
- Therefore, the public LE CoC API cannot be treated as a drop-in implementation of the community-researched Classic AAP channel. AIRX must not pass 0x1001 to the LE CoC API or guess a dynamic PSM.
- Classic AAP connectivity remains platform-restricted through the public Android SDK. Any alternative approach requires separate feasibility, security, Android-version, and distribution review.

### 3. Phase 07 transport implementation
- AndroidLeCocTransport implements the public Android LE CoC socket path on API 29+ when a real remote dynamic PSM is supplied.
- The transport reports raw stream chunks. It does not claim that each read is a complete AAP packet; framing and packet reassembly must be validated separately.
- AapTransportAssessment reports Classic AAP L2CAP as platform-restricted and distinguishes it from LE CoC availability.
- No AirPods dynamic LE PSM has been discovered by AIRX, and no actual AirPods connection has been verified through this transport.

### 4. Standard Android Bluetooth APIs
- Android 12+ requires runtime Nearby Devices permissions for scanning and connecting. Legacy Bluetooth permissions should be capped at API 30.
- Android 8–11 BLE scanning generally requires location permission; behavior can also depend on system location settings.
- AIRX currently uses BLE scanning and bonded-device listing. It does not yet establish an AirPods AAP session or decode live AirPods battery/control packets.

## Research-to-feature map

| Feature | Candidate data path | AIRX status |
|---|---|---|
| Device discovery | BLE advertisements + bonded devices | Implemented as candidate discovery; identity unverified |
| Battery (left/right/case) | BLE advertisement and/or AAP notifications | Research required; not implemented live |
| Wear / ear detection | BLE advertisement and/or AAP notifications | Research required; not implemented live |
| ANC / Transparency | AAP control channel on compatible hardware | Experimental research only; not implemented |
| Adaptive Audio / awareness | AAP, model and firmware dependent | Not tested |
| Head gestures | Model/firmware-specific accessory protocol | Not tested |
| Find My network features | Apple ecosystem services and accessory protocol | Out of scope for this phase |

## Transport design decisions
- Keep BLE scanning, GATT, LE CoC, Classic Bluetooth, and AAP/L2CAP as separate transport concepts.
- Do not make UI code construct protocol packets.
- Protocol handlers must validate message length, type, and framing before exposing typed domain events.
- A failed or unavailable transport must result in a clear unsupported/locked state, not a false success.
- Do not request root, Xposed, hidden APIs, or vendor spoofing as a baseline AIRX requirement. Any optional advanced integration requires a separate security and compatibility review.

## Evidence and validation requirements
For every protocol observation, record:
1. AirPods model and hardware identifier (if available).
2. Firmware version and pairing/connection state.
3. Android device, Android version, and Bluetooth stack/OEM.
4. Capture method and raw capture location (do not commit private identifiers).
5. Repeated observations and expected/actual decoded values.
6. Confidence: hypothesis, observed once, reproduced, or verified across devices.

## External research references
- Android BluetoothDevice API: https://developer.android.com/reference/android/bluetooth/BluetoothDevice
- Android Bluetooth permissions: https://developer.android.com/develop/connectivity/bluetooth/bt-permissions
- Android BLE scanner API: https://developer.android.com/reference/android/bluetooth/le/BluetoothLeScanner
- LibrePods (GPL-3.0; study and cite, do not copy into AIRX unless licensing is deliberately changed): https://github.com/librepods-org/librepods
- LibrePods AAP definitions: https://github.com/librepods-org/librepods/blob/main/docs/AAP%20Definitions.md
- LibrePods Android requirements and platform limitations: https://github.com/librepods-org/librepods/blob/main/android/README.md
- GreenPods (MIT; review exact files and notices before adapting): https://github.com/andrewkomkov/GreenPods
- Apple Find My network accessory specification: https://www.frandroid.com/wp-content/uploads/2020/06/Find_My_network_accessory_protocol_specification.pdf

## Open questions
- Which AirPods models expose stable battery and wear-state fields in advertisements?
- Is there a safe, distributable way to access the required Classic AAP channel on target Android versions without privileged APIs?
- Which model/firmware combinations accept noise-control commands?
- What changes across Android OEM Bluetooth stacks and future AirPods firmware?
