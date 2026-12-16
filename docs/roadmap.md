# AIRX Development Roadmap

This roadmap is staged so that each feature is backed by device and protocol validation.

## Phase 01 — Project foundation
- [x] Create public GitHub repository
- [x] Define project scope and architecture direction
- [x] Document model coverage principles
- [x] Create Android Studio / Gradle project
- [x] Add CI workflow and baseline build configuration
- [x] Add AIRX app identity, dark Material 3 theme, and initial Compose screen

## Phase 02 — Bluetooth discovery
- [x] Implement Android-version-aware permissions (Android 12+ Nearby Devices; Android 8–11 location permission)
- [x] Scan for nearby Bluetooth LE devices
- [x] Include already-paired Bluetooth devices
- [x] Identify candidates using Apple manufacturer ID and a lower-confidence AirPods-name hint
- [x] Add scan timeout, stop handling, and scanner error states
- [x] Display discovered devices without persistent device logging
- [ ] Validate live discovery and connection-state behavior on physical devices

## Phase 03 — Protocol research and device abstraction
- [x] Document publicly observable Bluetooth behavior and Android platform constraints
- [x] Define protocol transport interfaces without assuming proprietary channel access
- [x] Investigate accessory communication channels and document evidence gaps
- [x] Build an extensible AirPods model registry
- [x] Add hardware capability resolver with conservative unknown-model behavior
- [x] Separate hardware support from implementation / validation status
- [x] Add unit tests for model resolution and capability decisions
- [ ] Validate model recognition and capability assumptions on physical AirPods hardware

## Phase 04 — Core companion features
- [x] Add a live Android Bluetooth ACL connection-event monitor (transport connection only)
- [x] Add companion status models for left / right / case battery, ear detection, and noise-control modes
- [x] Add UI states that clearly show unavailable / unverified data instead of fabricated values
- [x] Add validation tests for unknown defaults and battery percentage bounds
- [ ] Decode real left / right / case battery values from a verified AirPods protocol
- [ ] Decode ear-detection state from a verified device report
- [ ] Send and verify noise-control commands on compatible physical AirPods
- [ ] Validate live connection, battery, ear detection, and noise-control behavior on physical devices

**Phase 04 implementation note:** Android ACL broadcasts provide transport-level connection events, not proof that the AirPods accessory protocol is active. Android's public Bluetooth APIs do not provide a universal per-earbud/case battery API. AIRX therefore displays unknown battery / ear / noise-control states until a model-specific decoder and command path are evidenced and tested.

## Phase 05 — Advanced features
- [ ] Controls and gesture support where technically possible
- [ ] Adaptive / awareness features where supported
- [ ] Notification and widget experience
- [ ] Last-connected information with explicit Android permissions

## Phase 06 — Validation
- [ ] Test across AirPods generations
- [ ] Test on multiple Android versions and manufacturers
- [ ] Document unsupported combinations
- [ ] Add regression tests for capability resolution

## Phase 07 — Release preparation
- [ ] Accessibility and UI polish
- [ ] Privacy and permission review
- [ ] Release signing and APK / AAB workflow
- [ ] User documentation and release notes

## Milestone policy
A feature is not considered supported merely because its UI exists. It must be implemented, tested on applicable hardware, and recorded in the compatibility matrix.
