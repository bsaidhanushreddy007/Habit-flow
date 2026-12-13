# HabitFlow 1.0 source bundle

Native Android habit tracker built with Kotlin, Jetpack Compose, Room and Glance.

## Build
1. Upload the contents of this folder into the root of `bsaidhanushreddy007/Habit-flow` (merge/replace matching files; do not upload the outer ZIP folder).
2. Keep the existing Gradle wrapper files if present. The repository workflow uses Gradle on GitHub Actions.
3. Commit to `main`, then open Actions → Build HabitFlow APK.
4. Download the `HabitFlow-debug-apk` artifact and install `app-debug.apk`.

## Data compatibility
The Room schema intentionally remains at database version 1 and keeps the existing `habits` and `habit_logs` columns. This avoids a destructive migration of the installed prototype database.

## Current implementation notes
This is a substantial first full-screen implementation, but not every item in the frozen product blueprint is production-complete. The current rank is derived from total completion records; rank thresholds are simple milestones. Weekly quests are starter templates and custom quests are in-memory UI state. Calendar displays recorded completion dates. Insights show basic completion aggregates. The widget remains a static Glance surface, exact-time reminders and full JSON/CSV backup workflows still need a later pass. Measurable and duration habit types currently record completion rather than partial incremental progress. Test before relying on it for long-term records.
