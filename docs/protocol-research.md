# Bluetooth and Accessory Protocol Research

## Research objective
Understand which AirPods functions can be accessed by a third-party Android application, using documented Android APIs and reproducible observations from supported hardware.

## Research principles
- Prefer public documentation and independently reproducible testing.
- Do not assume standard Bluetooth audio profiles expose Apple's additional controls.
- Keep transport, protocol framing, and feature semantics as separate layers.
- Record device model, firmware, Android version, and test result for each observation.
- Do not describe an undocumented behavior as stable or guaranteed.

## Initial investigation areas
1. Bluetooth discovery and advertised metadata.
2. Standard audio profile behavior and connection state.
3. Accessory-specific communication channels, if exposed and legally / technically accessible.
4. Battery reporting formats and update behavior.
5. Noise-control mode commands and acknowledgements on ANC-capable models.
6. Firmware and OS-version differences.

## External research starting points
These projects may provide useful prior art. Review their licenses, attribution requirements, implementation status, and device coverage before reusing any code:
- LibrePods: https://github.com/librepods-org/librepods
- GreenPods: https://github.com/andrewkomkov/GreenPods

AIRX will maintain its own compatibility notes and tests. No external project's behavior is assumed to work unchanged in AIRX.

## Open questions
- Which features are accessible through standard Android Bluetooth APIs?
- Which functions require accessory-specific protocol communication?
- Which functions are restricted by firmware, pairing state, or Apple ecosystem services?
- What is the safest permission model for scanning and optional location history?
