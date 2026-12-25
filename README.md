# Supto Clock

A personal Android clock utility with a Bengali/English interface and a purple Material 3 design.

## Features
- Live digital clock and analog clock
- Multiple one-time alarms with a selectable alarm sound
- Alarm notifications with 5-minute snooze and dismiss actions
- Countdown timer with pause, resume and reset
- Stopwatch with lap recording
- Bengali and English interface; light and dark themes
- Home-screen clock widget
- Re-schedules saved alarms and timers after reboot or app update
- No account, server, or network permission required for core features

## Compatibility
- Minimum Android: 6.0 (API 23)
- Target Android: API 35
- Built with Kotlin, Jetpack Compose, Material 3 and AndroidX
- Java 17

## Build and checks
Run the following tasks with Gradle 8.9 and JDK 17:

```bash
gradle testDebugUnitTest lintDebug assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions runs unit-test tasks, Android lint, and the debug APK build on pushes to `main`. Download the `Supto-Clock-v1.2.0-debug-apk` artifact from a successful run.

## Permissions and reliability notes
- Allow notifications so alarm and timer alerts can be shown.
- On Android 12+, allow Alarms & reminders / exact alarms for the most accurate delivery. If exact-alarm access is unavailable, the app uses an inexact fallback; delivery may be delayed by Android.
- Battery saver, Doze mode, vendor-specific background restrictions, and notification settings can affect alert delivery.
- The home-screen widget refreshes periodically; Android launchers may throttle widget updates.
- Device-level behavior must be verified on the target phone. CI build success is not a substitute for real-device testing.

## Distribution
The CI artifact is a debug-signed APK for personal testing and direct sharing. A production/release-signed APK requires a private signing keystore; do not commit that keystore or its passwords to this public repository.

## Privacy and security
- The app does not request internet access.
- App data backup is disabled in the manifest.
- Alarm, boot and widget receivers are not exported to other apps.
- Do not publish signing keys or passwords in source control.

## License
Personal project. Supto Clock is independent of Google Clock.
