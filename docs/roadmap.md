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
- [ ] Implement permission handling by Android version
- [ ] Scan for nearby Bluetooth devices
- [ ] Identify likely AirPods devices without relying on names alone
- [ ] Add connection and disconnection state handling
- [ ] Add privacy-conscious device logging

## Phase 03 — Protocol research and device abstraction
- [ ] Document publicly observable Bluetooth behavior
- [ ] Define protocol transport interfaces
- [ ] Investigate available accessory communication channels
- [ ] Build a model registry and capability resolver
- [ ] Record confidence and test status for each capability

## Phase 04 — Core companion features
- [ ] Battery reporting (left / right / case where available)
- [ ] Ear detection where exposed by the device
- [ ] Noise-control modes on compatible hardware
- [ ] Connection status and device information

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
