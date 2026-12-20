# Virtualization engine integration

This directory is reserved for CloneSpace's original runtime implementation and reviewed native components.

## Required runtime capabilities

Implement `VirtualEngine` in the app module and provide:
- runtime initialization during application startup;
- APK registration in a virtual package namespace without PackageInstaller;
- per-instance identity and data isolation;
- guest Activity routing into virtual processes;
- lifecycle, service, provider, broadcast and permission mediation;
- uninstall and complete virtual-data cleanup.

## Engineering constraints

- Do not use BlackBox or VirtualApp as the runtime foundation.
- Do not claim guest execution until an actual guest APK launches and passes isolation tests.
- A separate directory per clone is not sufficient isolation.
- Keep Android 14, 15 and 16 compatibility behind explicit API-level adapters.
