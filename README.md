# Supto Clock

A free Android clock app inspired by the clean, simple Material design language.

## Features
- Live digital clock and date
- Set an alarm with Android alarm notifications
- Countdown timer
- Stopwatch with lap recording
- Light and dark themes
- Bengali and English-friendly interface

## Compatibility
- Minimum Android version: Android 6.0 (API 23)
- Built with Kotlin, Jetpack Compose and Material 3
- No account, server, or internet connection required for core features

## Build
Open this project in the latest stable Android Studio and build the **debug APK** with:

```bash
gradle assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions
Every push to `main` starts the Android build workflow. When it succeeds, download the `Supto-Clock-debug-apk` artifact from the workflow run's **Artifacts** section.

## Permissions
Allow notifications. On Android 12 and newer, allow exact alarms in system settings for the most accurate alarm scheduling. Battery saver and device-specific background restrictions can still affect alarm delivery.

## License
Personal project. Google Clock is a separate Google product; Supto Clock is an independent app.
