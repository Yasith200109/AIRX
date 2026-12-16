# AirPods Compatibility Matrix

This matrix distinguishes known hardware capability from AIRX implementation status. A Bluetooth name match is not exact hardware identification. All protocol-derived features remain unverified by AIRX until tested on physical devices.

| AirPods family | Model recognition | Battery reporting | Ear detection | Noise-control hardware | Android noise-control commands |
|---|---|---|---|---|---|
| AirPods (1st gen) | Name alias only | Experimental research | Experimental research | Absent | Blocked |
| AirPods (2nd gen) | Name alias only | Experimental research | Experimental research | Absent | Blocked |
| AirPods (3rd gen) | Name alias only | Experimental research | Experimental research | Absent | Blocked |
| AirPods 4 | Name alias only | Experimental research | Experimental research | Absent | Blocked |
| AirPods 4 with ANC | Name alias only | Experimental research | Experimental research | Present | Experimental |
| AirPods Pro (1st gen) | Name alias only | Experimental research | Experimental research | Present | Experimental |
| AirPods Pro (2nd gen) | Name alias only | Experimental research | Experimental research | Present | Experimental |
| AirPods Pro 3 | Name alias only | Experimental research | Experimental research | Present | Experimental |
| AirPods Max | Name alias only | Experimental research | Not tested | Present | Experimental |
| AirPods Max (2nd gen) | Name alias only | Experimental research | Not tested | Present | Experimental |
| Unknown / future model | Unknown | Not tested | Not tested | Unknown | Not tested |

## Status definitions
- **Absent:** the model family does not contain the relevant hardware capability.
- **Blocked:** do not expose a control because the hardware capability is absent.
- **Experimental:** a plausible protocol path is documented by public research, but AIRX has not implemented and validated it.
- **Not tested:** no reliable AIRX evidence yet.
- **Verified:** only used after repeatable physical-device validation with recorded model, firmware, phone, and Android version.

## Rules
1. Never advertise a hardware capability on a model that does not contain it.
2. Distinguish hardware support from Android, firmware, and protocol limitations.
3. Record exact model identifiers and test conditions where possible.
4. Treat future AirPods models as unknown until tested; do not infer compatibility from naming.
5. Do not mark a feature supported merely because a protocol or UI control has been researched.
