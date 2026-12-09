# DroidLab X — Phase 01

Native Android (Kotlin) starter project for a KernelSU-capable device inspector.

## Phase 01 scope
- Read-only device/build information.
- Root access check using a fixed `su -c id` command.
- Basic KernelSU path hints (not definitive identification).
- GitHub Actions debug APK build.

## Build with GitHub Actions
1. Create a GitHub repository and upload this project.
2. Commit the files to the `main` branch.
3. Open **Actions** → **Build DroidLab X** → **Run workflow**.
4. Download the `DroidLabX-debug` artifact from the completed workflow.

## Safety notes
- The app does not execute user-entered shell commands.
- The root check is read-only and may trigger a KernelSU permission prompt.
- A successful `su` check confirms root access, not conclusively that KernelSU is the root manager.
- This is an initial scaffold; test on a spare/non-critical device state before adding write operations.

## Requirements
- Android Studio / Android Gradle Plugin 8.7.3
- JDK 17
- Gradle 8.9
