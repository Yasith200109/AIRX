# AirPods Compatibility Matrix

A Bluetooth name match is a user-editable hint, not authenticated hardware identification. Protocol parser fixtures do not establish live model compatibility. AIRX keeps model recognition, protocol evidence, and live feature validation separate.

## Model-family coverage

| AirPods family | Name recognition | Protocol profile | Live battery | Ear detection | Noise-control commands | Live transport |
|---|---|---|---|---|---|---|
| AirPods (1st gen) | Alias hint | No profile | Not verified | Not verified | Blocked (no ANC hardware) | Not verified |
| AirPods (2nd gen) | Alias hint | No profile | Not verified | Not verified | Blocked (no ANC hardware) | Not verified |
| AirPods (3rd gen) | Alias hint | No profile | Not verified | Not verified | Blocked (no ANC hardware) | Not verified |
| AirPods 4 | Alias hint | No profile | Not verified | Not verified | Blocked (no ANC hardware) | Not verified |
| AirPods 4 with ANC | Alias hint | No exact profile | Not verified | Not verified | Not implemented | Not verified |
| AirPods Pro (1st gen) | Alias hint | No exact profile | Not verified | Not verified | Not implemented | Not verified |
| AirPods Pro (2nd gen) | Alias hint | Community fixture profile: USB-C / firmware 7A305 | Not verified live | Not verified live | Not implemented | Not verified |
| AirPods Pro 3 | Alias hint | No exact profile; Pro 2 fixtures are not transferable proof | Not verified | Not verified | Not implemented | Not verified |
| AirPods Max | Alias hint | No exact profile | Not verified | Not verified | Not implemented | Not verified |
| AirPods Max (2nd gen) | Alias hint | No exact profile | Not verified | Not verified | Not implemented | Not verified |
| Unknown / future model | Unknown | No profile | Not verified | Not verified | Not implemented | Not verified |

## Protocol profile evidence

The profile registry currently contains one deliberately narrow entry: AirPods Pro 2 USB-C, firmware 7A305, backed by community AAP reference definitions for decoder fixture research. Its evidence level is COMMUNITY_REFERENCE, not a device capture or AIRX verification. It lists notification types 0x0004, 0x0006, and 0x0009 for test/reference purposes only.

Profiles require an exact model and firmware match. Unknown firmware and other model generations do not inherit this entry. Never enable a proprietary command based solely on a Bluetooth name alias or community fixture.

## Android / OEM validation matrix

| Test target | Android version | Status |
|---|---|---|
| Samsung Galaxy Note10+ 5G (SM-N976N) | Android 12 | Target device; physical compatibility run pending |
| Other Samsung devices | Android 8–15/API 26–35 | Not tested |
| Google Pixel devices | Android 8–15/API 26–35 | Not tested |
| Other Android OEMs | Android 8–15/API 26–35 | Not tested |

This matrix is a test plan, not a claim that all listed OS versions or OEM devices have been tested. Bluetooth stack behavior, permissions, firmware, and available transport APIs can vary by device.

## Android transport notes

- AIRX has a generic Android LE L2CAP CoC transport implementation for API 29+ when the accessory provides a valid dynamic LE PSM.
- This does not provide Classic AAP L2CAP connectivity. No AirPods dynamic LE PSM or live AirPods session has been verified.
- AIRX's target Samsung Galaxy Note10+ (Android 12) meets the Android API-level requirement for LE CoC, but that alone does not establish AirPods transport compatibility.

## Status definitions

- Alias hint: Bluetooth display name resembles a known model; hardware identity is not authenticated.
- Community reference: community protocol material supports fixture research; not an AIRX device capture.
- Device captured: raw packets captured from the named physical model and firmware, but not necessarily validated end-to-end.
- Device verified: repeatable physical-device tests confirm the stated behavior.
- Not verified: no live AIRX readout has been confirmed on physical hardware.
- Not implemented: no command path is connected to a real device.
- Blocked: the named model family does not contain the hardware capability.

## Rules

1. Never advertise a hardware capability on a model that does not contain it.
2. Distinguish hardware support from Android, firmware, and protocol limitations.
3. Record exact model identifiers, firmware, Android version, OEM, and test conditions where possible.
4. Treat future AirPods models as unknown until tested.
5. Never mark a feature supported merely because research, name matching, or fixture tests exist.
6. Never use a model alias as authorization to send a proprietary command.
