# AIRX Development Roadmap

This roadmap separates code completion from real-device verification. A feature is not supported merely because its UI, parser, or transport abstraction exists.

## Phase 01 — Project foundation
- [x] Create public GitHub repository and project documentation
- [x] Create Android Studio / Gradle project and CI baseline
- [x] Add AIRX identity, dark Material 3 theme, and initial Compose screen

## Phase 02 — Bluetooth discovery
- [x] Android-version-aware Bluetooth permissions
- [x] BLE scan and bonded-device listing
- [x] Candidate identification using Apple manufacturer ID / name hint
- [x] Scan timeout, stop handling, and scanner error states
- [x] Request location for BLE scan results on Android 12+ (CI pending physical check)
- [x] Show RSSI, manufacturer data and service UUIDs for test evidence
- [ ] Physical-device discovery validation (TEST 01, see physical-testing.md)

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
- [ ] Integrate verified live decoder events into the dashboard

**Phase 06 note:** parser and fixture tests are implemented. The public sample reference is for AirPods Pro 2 (USB-C), firmware 7A305; it does not prove Pro 3 compatibility.

## Phase 07 — Live transport foundation
- [x] Add Android public LE L2CAP CoC transport implementation (API 29+)
- [x] Keep raw transport stream chunks separate from AAP packet framing
- [x] Add explicit transport assessment for Classic AAP L2CAP vs LE CoC
- [x] Unit-test API-level, PSM, and platform-restriction decisions
- [x] Document Android public API limitation and avoid guessed PSM values
- [ ] Discover a real dynamic LE PSM from a supported accessory, if applicable
- [ ] Establish and verify an actual AirPods transport on physical hardware
- [ ] Capture Pro 3 traffic and determine whether this transport is applicable
- [ ] Integrate verified transport events with the existing AAP decoder

**Phase 07 status:** implementation foundation and automated tests are complete. Actual AirPods AAP connectivity is not complete: Android's public createL2capChannel() API is LE-only and requires a remote dynamic PSM. It is not a replacement for the community-researched Classic AAP L2CAP channel (commonly referenced as PSM 0x1001). No Pro 3 transport or packet capture has been verified. These tasks are intentionally deferred until after Phase 09.

## Phase 08 — Live telemetry and device controls
- [x] Add a telemetry state controller that applies decoded events to observable app state
- [x] Keep malformed / unknown packets from overwriting the last valid telemetry
- [x] Add unit tests for battery, ear-detection, noise-state updates, and observers
- [x] Connect telemetry state to the companion dashboard with honest unavailable states
- [x] Display packet rejection diagnostics without inventing readings
- [ ] Connect a real, verified AirPods transport to a model-specific packet framer
- [ ] Validate live left / right / case battery readings on named hardware and firmware
- [ ] Validate live wear / ear detection on physical AirPods
- [ ] Implement noise-control commands only after command format and model support are verified
- [ ] Confirm noise-control state changes on physical hardware
- [ ] Model- and firmware-specific live capability gating
- [ ] Physical-device tests and regression fixtures

**Phase 08 status:** the telemetry state pipeline, dashboard binding, and automated tests are implemented. This is not yet end-to-end live AirPods telemetry: Phase 07 has no verified AirPods transport, and no Pro 3 packet capture or command format has been validated. The dashboard therefore remains in an explicit waiting/unavailable state until verified packets are supplied. No noise-control commands are sent.

## Phase 09 — Universal compatibility
- [x] Maintain a model registry for AirPods 1 / 2 / 3 / 4 / 4 ANC, Pro generations, and Max generations
- [x] Improve normalized alias matching and prevent generic / ambiguous names from guessing a generation
- [x] Keep Bluetooth name matches explicitly classified as unverified hints
- [x] Add exact model + firmware protocol profile registry with conservative no-fallback behavior
- [x] Add unit tests for model-family aliases, ambiguous names, and firmware profile matching
- [x] Document model compatibility, evidence levels, and Android/OEM test matrix
- [ ] Validate every supported family on physical AirPods hardware
- [ ] Test multiple Android OEMs and Android versions
- [ ] Add repeatable device/firmware regression evidence

**Phase 09 status:** software compatibility foundation, model recognition tests, firmware profile gating, and compatibility documentation are implemented. Universal physical compatibility is not yet verified. The only protocol profile is a community-reference entry for AirPods Pro 2 USB-C firmware 7A305; it does not unlock live features.

## Phase 10 — Premium UI/UX
- [x] Redesign dashboard with a device-focused hero, status overview, connection history, and discovery sections
- [x] Add dedicated left / right / case battery meters with explicit waiting-for-data states
- [x] Improve readable hierarchy, contrast, status labels, permission feedback, and scan empty/error states
- [x] Refresh the home-screen widget visual design and make it open the AIRX dashboard when tapped
- [x] Keep connection notifications clearly described as Bluetooth transport events rather than claiming verified AirPods protocol connectivity
- [ ] Add model-specific device artwork / presentation after reliable model identification is available
- [ ] Add motion design and complete TalkBack / large-font accessibility testing

**Phase 10 status:** the premium dashboard, battery visualization states, clearer discovery and permission feedback, and refreshed interactive widget are implemented. The UI intentionally does not invent device-specific battery data or imply that a Bluetooth connection proves live AirPods protocol access. Animation and physical accessibility testing remain for the polish pass.

## Phase 11 — Release preparation
- [ ] Accessibility and UI polish review
- [ ] Privacy and permission review
- [ ] Release signing and APK / AAB workflow
- [ ] User documentation, changelog, and release notes
- [ ] Final compatibility and device test report

## Milestone policy
A feature is marked verified only after repeatable tests on named hardware, Android version, and firmware. Parser fixtures, successful CI, or a Bluetooth name match alone do not qualify.
