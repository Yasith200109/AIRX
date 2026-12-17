# AIRX Phase 07 Physical Testing Checklist

Hardware: Samsung Galaxy Note10+ 5G (SM-N976N), Android 12, One UI 4.1, no root. Accessory: AirPods Pro 3.

| ID | Test | Result | Evidence level |
|---|---|---|---|
| TEST 01 | Bluetooth discovery and identification | NOT RUN | 0 |
| TEST 02 | Connection monitoring | NOT RUN | 0 |
| TEST 03 | Protocol and transport investigation | NOT RUN | 0 |
| TEST 04 | Live telemetry | BLOCKED (no verified transport) | 0 |
| TEST 05 | Device controls | BLOCKED (no verified command path) | 0 |

## TEST 01 - Discovery and identification

- AirPods firmware: not yet recorded
- Preconditions: debug APK installed, Bluetooth on, Location on, Nearby devices and Precise location allowed.
- Steps: open the case near the phone, tap Scan devices, note entries and their data, repeat 3 times.
- Expected: an entry with Apple manufacturer data (0x004C) at strong signal, and/or a paired AirPods name entry.
- Actual: not run.
- Known limitations: 0x004C is sent by many Apple devices and does not identify AirPods. BLE addresses can rotate. A name or manufacturer match is level 1 only.
- Privacy: do not commit MAC addresses or full screenshots containing other people's devices.
