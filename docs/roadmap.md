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
- [x] Android-version-aware Bluetooth permissions
- [x] BLE scan and bonded-device listing
- [x] Candidate identification using Apple manufacturer ID / name hint
- [x] Scan timeout, stop handling, and scanner error states
- [ ] Physical-device discovery validation

## Phase 03 — Protocol research and device abstraction
- [x] Document Bluetooth behavior and Android platform constraints
- [x] Define transport interfaces and model registry
- [x] Add conservative hardware capability resolver and unit tests
- [ ] Validate model recognition on physical AirPods

## Phase 04 — Core companion features
- [x] Bluetooth ACL connection-event monitor
- [x] Battery, ear detection, and noise-control status models
- [x] Honest unavailable / unverified UI states
- [ ] Decode live battery and ear-detection reports
- [ ] Send and verify noise-control commands on compatible physical AirPods
- [ ] Physical-device validation

## Phase 05 — Advanced companion experience
- [x] Persist last Bluetooth-connected accessory and timestamp
- [x] Opt-in connection / disconnection notifications
- [x] Home-screen widget
- [x] Surface unvalidated gesture / awareness feature states
- [ ] Model-specific gesture and noise-control commands
- [ ] Physical-device validation

## Phase 06 — Protocol decoding foundation
- [x] Strict read-only AAP battery notification decoder
- [x] Strict read-only ear-detection notification decoder
- [x] Strict read-only noise-control notification decoder
- [x] Reject malformed, truncated, duplicate, and unknown packet values
- [x] Unit tests using published community sample packets
- [x] Document protocol provenance and model / firmware limitations
- [ ] Capture and validate real packets from AirPods Pro 3 on Samsung Note10+ (Android 12)
- [ ] Establish reliable AAP transport on supported Android devices
- [ ] Integrate verified live decoder events into the dashboard
- [ ] Confirm battery / wear / ANC reports against physical state

**Phase 06 note:** parser and fixture tests are implemented. This is not live AirPods protocol integration: no AAP transport or Pro 3 packet capture has been validated. The public sample reference is for AirPods Pro 2 (USB-C), firmware 7A305, and may not match Pro 3.

## Phase 07 — Release preparation
- [ ] Accessibility and UI polish
- [ ] Privacy and permission review
- [ ] Release signing and APK / AAB workflow
- [ ] User documentation and release notes

## Milestone policy
A feature is not supported merely because its UI or parser exists. It must be implemented, tested on applicable hardware, and recorded in the compatibility matrix.
