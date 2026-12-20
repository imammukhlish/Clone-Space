# ADR 0001: Original MultiDroid-Inspired Runtime

- Status: Accepted
- Target: Android 14–16 (API 34–36)

## Decision

CloneSpace will implement its own application virtualization runtime. BlackBox and VirtualApp are not runtime foundations. They may not be copied or embedded as the engine.

The host app is a native Android application. Guest APKs are imported and registered in a virtual package namespace. The long-term runtime must provide guest process bootstrap, component dispatch, framework service mediation, and per-instance storage isolation.

## Constraints

Android third-party apps cannot replace the system server or obtain unrestricted access to ART/Binder internals through public APIs. A no-root implementation therefore requires a carefully scoped host-process virtualization design and may encounter platform restrictions that differ across API 34, 35, and 36.

A technical feasibility spike must validate guest process execution before broader feature work. Do not describe APK metadata parsing or folder separation as a working clone.

## Initial subsystem boundaries

- `runtime/core`: runtime lifecycle and stable interfaces.
- `runtime/package-manager`: virtual package and APK metadata registry.
- `runtime/process-manager`: guest process/session lifecycle.
- `runtime/component-manager`: Activity/Service/Receiver/Provider routing.
- `filesystem`: per-instance virtual storage namespace and path mapping.
- `compatibility`: API-level capability detection and platform-specific adapters.
- `security`: instance isolation and permission boundary tests.

## Acceptance gate for first real clone

A sample APK must:
1. Be imported without PackageInstaller.
2. Be registered in the virtual package registry.
3. Start its guest Activity through the runtime.
4. Persist app data across relaunch.
5. Have separate data from a second instance.
6. Pass on a physical API 34, 35, and 36 device/emulator.
