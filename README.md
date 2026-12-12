# HabitFlow Android

GitHub-ready Android Studio project with a GitHub Actions workflow to build a debug APK.

## Generate the APK from GitHub

1. Download and extract this ZIP.
2. Create a new GitHub repository (for example, `HabitFlow`).
3. Upload **the contents of the extracted `HabitFlow` folder** to the repository root.
   The `.github/workflows/android-apk.yml` file must be at that exact path.
4. Commit the files to `main` (or `master`).
5. Open the repository's **Actions** tab.
6. Select **Build HabitFlow APK**.
7. If it did not start automatically, choose **Run workflow**.
8. Open the completed workflow run and scroll to **Artifacts**.
9. Download `HabitFlow-debug-apk` and extract it. The installable file is `app-debug.apk`.

The workflow uses JDK 17 and Gradle 8.9, then runs `:app:assembleDebug`.
No Gradle wrapper is required by this workflow because GitHub Actions installs Gradle directly.

## Build locally

Open the project folder in Android Studio and allow it to sync. Run the `app` configuration
on an Android device or emulator.

## Current implementation status

This is an initial project scaffold, not the fully completed HabitFlow 1.0 specification.
It currently includes the Compose dashboard, Room-backed habit creation and daily completion,
four habit type choices, and a basic Glance widget scaffold. Calendar analytics, advanced
streak/grace-day logic, complete widget interactions, production reminders, and robust
backup/restore still require implementation and testing.
