# Bluetooth and Accessory Protocol Research

## Research objective
Determine which AirPods functions a third-party Android application can access, separating standard Bluetooth behavior from Apple-specific accessory behavior. All protocol-dependent features remain experimental until AIRX has reproducible packet evidence and physical-device tests.

## Findings from public research

### 1. Bluetooth Low Energy advertisements
- Android exposes BLE scan results through the public Bluetooth LE APIs, subject to runtime permissions and OS behavior.
- Apple manufacturer data uses Bluetooth company identifier `0x004C`. This identifies Apple as the manufacturer-data namespace; it does **not** uniquely identify AirPods or a specific AirPods model.
- Community protocol research reports battery and wear-state information in AirPods BLE advertisements. AIRX has not yet implemented a decoder or verified these fields against its supported models.
- BLE advertisements are therefore a promising, low-privilege research path for battery and ear/wear-state features.

### 2. Apple Accessory Protocol (AAP)
- Public reverse-engineering projects document an accessory protocol used for richer AirPods controls and notifications.
- Community implementations report use of an L2CAP channel (commonly documented as PSM `0x1001`) for AAP communication. This is proprietary/undocumented behavior, not a stable Android SDK contract.
- Android Bluetooth-stack behavior and non-SDK restrictions can prevent a normal third-party app from opening the required channel on some OS/device combinations.
- Noise-control commands, adaptive features, gestures, and other controls must remain gated behind runtime capability checks and verified transport availability.
- AIRX will not copy protocol code or packet definitions until each upstream project's license and attribution requirements have been reviewed.

### 3. Standard Android Bluetooth APIs
- Android 12+ requires runtime Nearby Devices permissions for scanning and connecting. Legacy Bluetooth permissions should be capped at API 30.
- Android's Companion Device Manager is an alternative for companion-device association and can avoid location permission for its system-mediated selection flow.
- Android 8–11 BLE scanning generally requires location permission; scan behavior can also depend on system location settings.
- AIRX currently uses BLE scanning and bonded-device listing. It does not yet establish an AAP session or decode AirPods battery/control packets.

## Research-to-feature map

| Feature | Candidate data path | AIRX status |
|---|---|---|
| Device discovery | BLE advertisements + bonded devices | Implemented as candidate discovery; identity unverified |
| Battery (left/right/case) | BLE advertisement and/or AAP notifications | Research required; not implemented |
| Wear / ear detection | BLE advertisement and/or AAP notifications | Research required; not implemented |
| ANC / Transparency | AAP control channel on compatible hardware | Experimental research only; not implemented |
| Adaptive Audio / awareness | AAP, model and firmware dependent | Not tested |
| Head gestures | Model/firmware-specific accessory protocol | Not tested |
| Find My network features | Apple ecosystem services and accessory protocol | Out of scope for this phase |

## Transport design decisions
- Keep BLE scanning, any future GATT access, classic Bluetooth, and AAP/L2CAP behind separate transport boundaries.
- Do not make UI code construct protocol packets.
- Protocol handlers must validate message length, type, and checksum/framing where applicable before exposing typed domain events.
- A failed or unavailable transport must result in a clear unsupported/locked state, not a false success.
- Do not request root, Xposed, hidden APIs, or vendor spoofing as a baseline AIRX requirement. Any future optional advanced integration requires a separate security and compatibility review.

## Evidence and validation requirements
For every protocol observation, record:
1. AirPods model and hardware identifier (if available).
2. Firmware version and pairing/connection state.
3. Android device, Android version, and Bluetooth stack/OEM.
4. Capture method and raw capture location (do not commit private identifiers).
5. Repeated observations and expected/actual decoded values.
6. Confidence: hypothesis, observed once, reproduced, or verified across devices.

## External research references
- Android Bluetooth permissions: https://developer.android.com/develop/connectivity/bluetooth/bt-permissions
- Android BLE scanner API: https://developer.android.com/reference/android/bluetooth/le/BluetoothLeScanner
- LibrePods (GPL-3.0; study and cite, do not copy into AIRX unless licensing is deliberately changed): https://github.com/librepods-org/librepods
- LibrePods AAP definitions: https://github.com/librepods-org/librepods/blob/main/docs/AAP%20Definitions.md
- LibrePods Android requirements and platform limitations: https://github.com/librepods-org/librepods/blob/main/android/README.md
- GreenPods (MIT; review exact files and notices before adapting): https://github.com/andrewkomkov/GreenPods
- Apple Find My network accessory specification (background on Apple BLE manufacturer data): https://www.frandroid.com/wp-content/uploads/2020/06/Find_My_network_accessory_protocol_specification.pdf

## Open questions
- Which AirPods models expose stable battery and wear-state fields in advertisements?
- Can AIRX's supported Android versions open the required accessory channel without privileged APIs?
- Which model/firmware combinations accept noise-control commands?
- What changes across Android OEM Bluetooth stacks and future AirPods firmware?
