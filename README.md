# HabitFlow Android

A native Android starter project for the HabitFlow specification.

## Included
- Kotlin + Jetpack Compose + Material 3
- Room persistence for habits and daily logs
- Four habit types: completion, measurable, duration, avoidance
- Daily dashboard with completion progress
- Add and archive habits
- Habit completion / undo
- JSON backup export/import foundation
- Jetpack Glance widget scaffold
- DataStore preferences dependency
- WorkManager dependency for flexible background work

## Build
1. Install Android Studio (Ladybug or newer) and Android SDK.
2. Open this folder in Android Studio.
3. Allow Gradle sync to complete.
4. Run the `app` configuration on a device or emulator.

The project uses Android Gradle Plugin 8.7.3 and compile SDK 35.
A Gradle wrapper is not included; Android Studio can generate/download the matching Gradle distribution during sync.

## Important
This is the first source-code delivery, not a prebuilt APK. Calendar analytics, advanced streak/grace-day policy, scheduled notifications, full-size widget actions, achievement engine, CSV export, and production-grade backup validation remain planned implementation work. They should be completed and tested before treating this as a release build.
