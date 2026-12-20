# CloneSpace

**MultiDroid-inspired Android application virtualization research project.**

CloneSpace is intended to be an original, no-root application virtualization runtime for Android 14–16 (API 34–36). It is not a WebView wrapper, emulator, Android Work Profile manager, BlackBox fork, or VirtualApp fork.

## Current repository milestone

This repository is the host-app and CI foundation only.

Implemented:
- Native Kotlin / Jetpack Compose host app.
- APK import using Android Storage Access Framework.
- APK package metadata inspection.
- Virtual runtime interface boundary.
- GitHub Actions debug APK build.

Not implemented yet:
- Guest APK execution.
- Virtual Package Manager.
- Virtual Activity / Service / Receiver / Provider dispatch.
- Virtual process lifecycle.
- Full Android framework and Binder compatibility.
- Per-instance data isolation enforced by a working runtime.

The UI must not claim an APK is cloned until the guest runtime actually installs and launches it virtually.

## Non-negotiable architecture policy

- Original CloneSpace runtime; do not use BlackBox or VirtualApp as the engine foundation.
- No WebView, emulator, or Work Profile as the primary engine.
- No normal host installation of guest APKs as a substitute for virtualization.
- Target Android API 34, 35, and 36.
- Multi-instance design with isolated virtual identity, process lifecycle, and app data.
- Do not claim universal compatibility; Play Integrity, DRM, signature checks, and hidden/system APIs can prevent some apps from working.

## Build

CI uses:
- Ubuntu GitHub Actions runner
- JDK 17
- Android SDK platform 35 / build-tools 35.0.0
- Gradle 8.11.1
- Android Gradle Plugin 8.9.2

Run locally where Android SDK is installed:

```bash
gradle --no-daemon :app:assembleDebug
```

The CI workflow uploads `CloneSpace-debug` as a downloadable artifact for 14 days.

## Next engineering milestone

Build the original runtime foundation in small, testable layers:
1. Virtual package registry and APK metadata model.
2. Instance identity and storage namespace.
3. Guest process bootstrap feasibility spike on API 34–36.
4. Activity/component dispatch feasibility spike.
5. Runtime isolation tests.

A package registry or separate data folder alone does not constitute application virtualization. Guest code must execute through the virtual runtime without normal package installation.
