# AIRX Protocol Decoder

## Scope
AIRX includes a strict, read-only decoder for selected Apple Accessory Protocol (AAP) notification packet shapes documented by community reverse engineering. The decoder does not open an AAP channel, send a handshake, issue control commands, or claim universal compatibility.

## Supported message shapes
| AAP message | Decoded fields | Validation |
|---|---|---|
| Battery (0x0004) | Left / right / case percentage and charging status | Count, exact length, component IDs, framing, bounds, status values, duplicates |
| Ear detection (0x0006) | Primary / secondary pod state and combined state | Exact length and known pod-state values |
| Noise control (0x0009, subtype 0x0D) | Off / ANC / Transparency / Adaptive | Exact length, subtype, mode and reserved bytes |

Malformed or unknown packets return an explicit ignored result and never create a fake status.

## Evidence limitations
The community reference describes captures from AirPods Pro 2 (USB-C), firmware 7A305. These are not Apple-published stable APIs. AIRX has not verified identical layouts across AirPods generations, Pro 3, firmware releases, or Android Bluetooth stacks.

**AirPods Pro 3:** parser fixtures are not proof that Pro 3 sends these exact messages. Do not claim Pro 3 support until packets captured from that model are decoded and checked against known physical state.

## Transport limitation
The AccessoryTransport remains an abstraction. AIRX does not yet establish an AAP L2CAP session on the user's Android phone. Android public APIs and OEM Bluetooth stacks may restrict access to this reverse-engineered channel. Live battery, ear detection, and ANC status therefore remain unavailable until transport access and physical validation are complete.

## Tests
Unit tests cover documented sample packets plus malformed headers, truncated packets, invalid percentages, and unknown modes. CI validates parser fixtures only, not a real AirPods device.

## Reference
LibrePods community AAP definitions (GPL-3.0 project; research reference only, no code copied): https://github.com/librepods-org/librepods/blob/main/docs/AAP%20Definitions.md
