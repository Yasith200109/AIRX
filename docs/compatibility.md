# AirPods Compatibility Matrix

A Bluetooth name match is not exact hardware identification. Protocol parser fixtures do not establish live model compatibility.

| AirPods family | Model recognition | AAP parser fixture coverage | Live battery | Ear detection | Noise-control commands | Live transport |
|---|---|---|---|---|---|---|
| AirPods (1st gen) | Name alias only | Not validated | Not verified | Not verified | Blocked (no ANC hardware) | Not verified |
| AirPods (2nd gen) | Name alias only | Not validated | Not verified | Not verified | Blocked (no ANC hardware) | Not verified |
| AirPods (3rd gen) | Name alias only | Not validated | Not verified | Not verified | Blocked (no ANC hardware) | Not verified |
| AirPods 4 | Name alias only | Not validated | Not verified | Not verified | Blocked (no ANC hardware) | Not verified |
| AirPods 4 with ANC | Name alias only | Pro 2 reference fixtures only | Not verified | Not verified | Not implemented | Not verified |
| AirPods Pro (1st gen) | Name alias only | Pro 2 reference fixtures only | Not verified | Not verified | Not implemented | Not verified |
| AirPods Pro (2nd gen) | Name alias only | Pro 2 USB-C / firmware 7A305 reference fixtures | Not verified live | Not verified live | Not implemented | Not verified |
| AirPods Pro 3 | Name alias only | Pro 2 reference fixtures only; Pro 3 not validated | Not verified | Not verified | Not implemented | Not verified |
| AirPods Max | Name alias only | Not validated | Not verified | Not verified | Not implemented | Not verified |
| AirPods Max (2nd gen) | Name alias only | Not validated | Not verified | Not verified | Not implemented | Not verified |
| Unknown / future model | Unknown | Not tested | Not verified | Not verified | Not implemented | Not verified |

## Android transport notes
- AIRX has a generic Android LE L2CAP CoC transport implementation for API 29+ when the accessory provides a valid dynamic LE PSM.
- This does not provide Classic AAP L2CAP connectivity. No AirPods dynamic LE PSM or live AirPods session has been verified.
- AIRX's target Samsung Galaxy Note10+ (Android 12) meets the Android API-level requirement for LE CoC, but that alone does not establish AirPods transport compatibility.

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
