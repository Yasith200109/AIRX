# AirPods Compatibility Matrix

A Bluetooth name match is not exact hardware identification. Protocol parser fixtures do not establish live model compatibility.

| AirPods family | Model recognition | AAP parser fixture coverage | Live battery | Ear detection | Noise-control commands |
|---|---|---|---|---|---|
| AirPods (1st gen) | Name alias only | Not validated | Not verified | Not verified | Blocked (no ANC hardware) |
| AirPods (2nd gen) | Name alias only | Not validated | Not verified | Not verified | Blocked (no ANC hardware) |
| AirPods (3rd gen) | Name alias only | Not validated | Not verified | Not verified | Blocked (no ANC hardware) |
| AirPods 4 | Name alias only | Not validated | Not verified | Not verified | Blocked (no ANC hardware) |
| AirPods 4 with ANC | Name alias only | Pro 2 reference fixtures only | Not verified | Not verified | Not implemented |
| AirPods Pro (1st gen) | Name alias only | Pro 2 reference fixtures only | Not verified | Not verified | Not implemented |
| AirPods Pro (2nd gen) | Name alias only | Pro 2 USB-C / firmware 7A305 reference fixtures | Not verified live | Not verified live | Not implemented |
| AirPods Pro 3 | Name alias only | Pro 2 reference fixtures only; Pro 3 not validated | Not verified | Not verified | Not implemented |
| AirPods Max | Name alias only | Not validated | Not verified | Not verified | Not implemented |
| AirPods Max (2nd gen) | Name alias only | Not validated | Not verified | Not verified | Not implemented |
| Unknown / future model | Unknown | Not tested | Not verified | Not verified | Not implemented |

## Status definitions
- **Not validated:** no repeatable physical-device evidence for this model.
- **Fixture coverage:** tests use documented community sample packets; this does not prove a real device emits the same format.
- **Not verified:** no live AIRX readout has been confirmed on physical hardware.
- **Not implemented:** no command path is connected to a real device.
- **Blocked:** hardware capability is absent.

## Rules
1. Never advertise a hardware capability on a model that does not contain it.
2. Distinguish hardware support from Android, firmware, and protocol limitations.
3. Record exact model identifiers and test conditions where possible.
4. Treat future AirPods models as unknown until tested.
5. Never mark a feature supported merely because research or fixture tests exist.
