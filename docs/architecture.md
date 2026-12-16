# AIRX Architecture

## Goals
AIRX separates Android platform concerns, Bluetooth transport, accessory protocol handling, device identity, and user-facing features. Model-specific behavior must stay out of the UI.

## Current package boundaries
- `app`: application entry point and Compose presentation.
- `bluetooth`: Android BLE scanning, permission checks, bonded-device discovery, and candidate identification.
- `device`: normalized AirPods model registry and hardware/protocol capability resolution.
- `protocol`: transport contracts and future typed accessory-protocol handlers.

## Dependency direction
- UI depends on device/domain models and use-case-facing interfaces, not Android Bluetooth internals.
- Bluetooth transports do not depend on UI modules.
- Protocol handlers use transport interfaces and expose typed operations/events.
- Device capability resolution determines which controls may be shown.
- The UI must not infer support solely from a Bluetooth name.

## Device identity and capabilities
- `AirPodsModelRegistry` maps known aliases to normalized model families. A name match is a hint, not proof of exact hardware identity.
- `DeviceCapabilityResolver` describes hardware support separately from implementation/validation state.
- Capability availability states: `VERIFIED`, `EXPERIMENTAL`, `BLOCKED`, and `NOT_TESTED`.
- Unknown and future models must remain conservative; they must not inherit unverified capabilities.

## Transport contracts
- `AccessoryTransport` is the boundary for a future authenticated accessory session.
- BLE advertisements, classic Bluetooth, and AAP/L2CAP are separate channel types.
- The interface does not implement a proprietary protocol or imply that Android can open every channel.
- A concrete transport must report failure explicitly and never silently treat a command as successful.

## Platform considerations
Bluetooth permissions differ across Android releases. Android 12+ uses Nearby Devices permissions; Android 8–11 scanning requires the legacy location permission path. Companion Device Manager may be evaluated for user-mediated pairing.
Background operation, notifications, and widgets must follow Android platform restrictions.

## Testing strategy
Use unit tests for model alias resolution and capability decisions, fake transports for protocol-independent logic, and physical-device tests for Bluetooth and accessory behavior. No feature is VERIFIED until tested on stated hardware and Android configurations.
