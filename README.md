<div align="center">

# Supto Clock

**A clean, bilingual Android clock app for everyday timekeeping.**

[![Android CI](https://github.com/mhsupto7860/MyClock/actions/workflows/android.yml/badge.svg?branch=main)](https://github.com/mhsupto7860/MyClock/actions/workflows/android.yml)
[![Version](https://img.shields.io/badge/version-1.2.0-6D4AFF)](https://github.com/mhsupto7860/MyClock/actions)
[![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)

</div>

---

Supto Clock is a personal Android clock utility with a purple Material 3 interface, Bengali and English language support, and the essential tools for managing your day.

## Features

| Feature | What it does |
| --- | --- |
| **Digital & analog clock** | View the current time in two styles |
| **Multiple alarms** | Create one-time alarms and choose an alarm sound |
| **Alarm actions** | Snooze for 5 minutes or dismiss from the notification |
| **Countdown timer** | Start, pause, resume and reset a timer |
| **Stopwatch** | Track elapsed time and record laps |
| **Bilingual interface** | Switch between Bengali and English |
| **Themes** | Light and dark appearance |
| **Home-screen widget** | Keep the time visible from your launcher |
| **Reboot recovery** | Restore saved alarms and timer state after reboot or app update |

## Screenshots

Screenshots will be added after the interface is captured on a device.

## Download

The latest verified CI build is available from GitHub Actions:

1. Open the [latest successful workflow run](https://github.com/mhsupto7860/MyClock/actions/workflows/android.yml).
2. Open a successful run on the `main` branch.
3. Under **Artifacts**, download `Supto-Clock-v1.2.0-debug-apk`.
4. Extract the ZIP and install the APK on your Android device.

> **Build type:** The shared CI APK is debug-signed and intended for personal testing and direct sharing. It is not a Play Store release. Android may ask you to allow installation from your file manager.

## Compatibility & technology

- Minimum Android version: **Android 6.0 (API 23)**
- Compile / target SDK: **35**
- Language: **Kotlin**
- UI: **Jetpack Compose + Material 3**
- Runtime: **Java 17**

## Build from source

### Requirements

- JDK 17
- Gradle 8.9
- Android SDK with the required platform and build tools

### Build and verify

```bash
gradle testDebugUnitTest lintDebug assembleDebug
```

The debug APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

### Continuous integration

GitHub Actions runs unit-test tasks, Android lint and the debug APK build when changes are pushed to `main`. The workflow also uploads the APK as a downloadable artifact.

## Permissions & reliability

- Allow notifications so alarm and timer alerts can appear.
- On Android 12 and later, grant **Alarms & reminders / exact alarm** access for the most accurate alarm delivery.
- If exact-alarm access is unavailable, the app uses an inexact fallback; Android may deliver it later than requested.
- Battery saver, Doze mode, manufacturer-specific background limits and notification settings can affect alerts.
- Android launchers may throttle periodic home-screen widget updates.
- CI success confirms the automated build and checks; it does not replace testing on a physical device.

## Privacy & security

- Core features do not require an account, server or internet permission.
- App data backup is disabled.
- Alarm, boot and widget receivers are not exported to other apps.
- Never commit signing keystores, passwords, API keys or other secrets to this public repository.

For security concerns, please see [SECURITY.md](SECURITY.md).

## Contributing

Bug reports and focused improvements are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening an issue or pull request.

## License

This is a personal project. No open-source license has been applied; all rights are reserved by the repository owner unless stated otherwise. Supto Clock is an independent project and is not affiliated with Google Clock.
