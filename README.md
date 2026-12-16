# AIRX

**Your AirPods. Unlocked.**

AIRX is an Android companion app project aiming to provide a unified experience for Apple AirPods across supported models.

> **Project status:** Phase 01 foundation committed. Bluetooth and accessory features are not implemented yet; hardware support must be validated on real devices.

## Project goals
- Discover and identify supported AirPods over Bluetooth.
- Display left, right, and case battery information where available.
- Expose compatible listening controls such as Noise Cancellation and Transparency only on hardware that supports them.
- Build a model-aware compatibility layer so unsupported features are never presented as available.
- Provide a clean, native Android experience.

## Planned model coverage
The compatibility registry is intended to cover AirPods (1st, 2nd, and 3rd generation), AirPods 4, AirPods 4 with ANC, AirPods Pro (1st, 2nd, and 3rd generation), and AirPods Max generations. Coverage will be marked per feature and verified against physical hardware. Future models can be added through the registry.

## Technology direction
- Kotlin
- Jetpack Compose and Material 3
- Android Bluetooth APIs
- MVVM with clean architecture boundaries
- Gradle and GitHub Actions

The initial app targets Android 8.0 (API 26) and compiles against Android 15 (API 35). This is a starting baseline and may be raised as platform requirements are validated.

## Repository layout
- app/ — Android application
- core/bluetooth/ — Bluetooth discovery and connection
- core/protocol/ — Protocol abstraction and implementations
- core/device/ — Device models and compatibility registry
- core/common/ — Shared utilities and result types
- feature/ — Dashboard, battery, noise-control, gestures, and settings
- docs/ — Architecture, compatibility, protocol research, and roadmap

## Important compatibility note
AIRX cannot add physical capabilities that an AirPods model does not contain. For example, ANC controls are relevant only to models with ANC hardware. Android version, firmware, Bluetooth behavior, and protocol availability may also limit individual features.

## Development
Open this repository in Android Studio as a Gradle project. GitHub Actions builds the debug APK and runs JVM unit tests on pushes and pull requests. See docs/roadmap.md for planned milestones.

## Credits
Developed by **Yasith Dissanayake**.

## Disclaimer
AIRX is an independent community project and is not affiliated with, endorsed by, or sponsored by Apple Inc. AirPods is a trademark of Apple Inc. Protocol compatibility is experimental until verified on supported devices.
