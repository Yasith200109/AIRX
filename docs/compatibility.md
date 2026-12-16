# AirPods Compatibility Matrix

This is the planned coverage list, not a claim that every feature already works. Each capability must be verified on physical hardware and recorded with an evidence / test note.

| AirPods family | Planned recognition | Battery | Noise control |
|---|---|---|---|
| AirPods (1st gen) | Planned | To verify | No ANC hardware |
| AirPods (2nd gen) | Planned | To verify | No ANC hardware |
| AirPods (3rd gen) | Planned | To verify | No ANC hardware |
| AirPods 4 | Planned | To verify | No ANC hardware |
| AirPods 4 with ANC | Planned | To verify | To verify |
| AirPods Pro (1st gen) | Planned | To verify | To verify |
| AirPods Pro (2nd gen) | Planned | To verify | To verify |
| AirPods Pro 3 | Planned | To verify | To verify |
| AirPods Max generations | Planned | To verify | To verify |

## Capability status definitions
- **Unsupported:** hardware does not provide the capability, or there is no viable path known.
- **Experimental:** implementation or protocol behavior is under investigation.
- **Available:** implemented but not yet fully validated across supported configurations.
- **Verified:** tested successfully on the stated hardware and Android configuration.

## Rules
1. Never advertise a hardware capability on a model that does not contain it.
2. Distinguish hardware support from Android / firmware / protocol limitations.
3. Record exact model identifiers and test conditions where possible.
4. Treat future AirPods models as unknown until tested; do not infer compatibility from naming.
