# AIRX Architecture

## Goals
AIRX separates Android platform concerns, Bluetooth transport, accessory protocol handling, device identity, and user-facing features. This keeps model-specific behavior out of the UI.

## Proposed layers
- **app:** Application entry point, dependency wiring, navigation, and app lifecycle.
- **core:common:** Shared result types, logging abstractions, dispatchers, and utilities.
- **core:bluetooth:** Android Bluetooth permissions, scanning, connection lifecycle, and transport primitives.
- **core:protocol:** Protocol-independent interfaces plus model/protocol-specific message handling. Protocol details remain experimental until validated.
- **core:device:** Device identity, model registry, firmware metadata (when available), and feature capability resolution.
- **feature modules:** Compose screens and presentation logic for dashboard, battery, noise controls, gestures, and settings.

## Dependency direction
- Feature modules depend on core interfaces, not Android Bluetooth implementation details.
- Bluetooth transport does not depend on UI modules.
- Protocol handlers expose typed operations and events.
- Device capability resolution determines which controls are available.
- The UI renders capabilities; it does not guess them from a product name.

## Key domain concepts
- AirPodsDevice: a discovered or connected accessory.
- AirPodsModel: normalized model identity.
- DeviceCapabilities: capabilities confirmed or tentatively available for a model.
- CapabilityStatus: unsupported, experimental, available, or verified.
- ConnectionState: scanning, connecting, connected, disconnected, or failed.

These are conceptual names and may change during implementation.

## Platform considerations
Bluetooth permissions differ across Android releases. Location-related behavior must be permission-gated and explained to the user. Background operation, notifications, and widgets will be designed around current Android platform restrictions.

## Testing strategy
Use unit tests for model identification and capability resolution, fake transports for protocol-independent logic, and physical-device tests for Bluetooth and accessory behavior.
