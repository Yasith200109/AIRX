# AIRX Architecture

## Goals
AIRX separates Android platform concerns, Bluetooth transport, accessory protocol handling, device identity, and user-facing features. Model-specific behavior must stay out of the UI.

## Current package boundaries
- app: application entry point and Compose presentation.
- bluetooth: Android BLE scanning, permission checks, bonded-device discovery, and candidate identification.
- device: normalized AirPods model registry and hardware/protocol capability resolution.
- protocol: transport contracts, Android transport implementations, transport assessment, and typed accessory-protocol handlers.

## Dependency direction
- UI depends on device/domain models and use-case-facing interfaces, not Android Bluetooth internals.
- Bluetooth transports do not depend on UI modules.
- Protocol handlers use transport interfaces and expose typed operations/events.
- Device capability resolution determines which controls may be shown.
- The UI must not infer support solely from a Bluetooth name.

## Device identity and capabilities
- AirPodsModelRegistry maps known aliases to normalized model families. A name match is a hint, not proof of exact hardware identity.
- DeviceCapabilityResolver describes hardware support separately from implementation/validation state.
- Capability availability states: VERIFIED, EXPERIMENTAL, BLOCKED, and NOT_TESTED.
- Unknown and future models must remain conservative; they must not inherit unverified capabilities.

## Transport contracts
- AccessoryTransport is the boundary for byte-stream accessory sessions.
- BLE advertisements, GATT, LE CoC, Classic Bluetooth, and AAP/Classic L2CAP are separate channel concepts.
- AndroidLeCocTransport uses Android's public LE CoC socket API (API 29+) and requires a remote dynamic LE PSM.
- LE CoC raw reads are stream chunks, not guaranteed AAP message boundaries. A framing/reassembly layer is required before the AAP decoder.
- Android's public LE CoC API is not a general Classic L2CAP socket and must not be presented as an AAP transport.
- A concrete transport must report failure explicitly and never silently treat a command as successful.

## Platform considerations
Bluetooth permissions differ across Android releases. Android 12+ uses Nearby Devices permissions; Android 8–11 uses the legacy location permission path for BLE scanning. Public API availability does not guarantee that a given accessory exposes a compatible transport.

Background operation, notifications, and widgets must follow Android platform restrictions.

## Testing strategy
Use unit tests for model alias resolution, capability decisions, and transport assessment; fake transports for protocol-independent logic; and physical-device tests for Bluetooth and accessory behavior. No feature is VERIFIED until tested on stated hardware and Android configurations.
