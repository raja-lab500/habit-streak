# Habit Streak

A small, offline Android app for building daily habits. Tick off what you did today, see your streaks, and look back at past months in a calendar view.

![Platform](https://img.shields.io/badge/platform-Android-3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)
![minSdk](https://img.shields.io/badge/minSdk-26-informational)
![Version](https://img.shields.io/badge/version-1.0.0-blue)
![License](https://img.shields.io/badge/license-MIT-yellow)

## Table of contents

- [Screenshots](#screenshots)
- [Features](#features)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Permissions](#permissions)
- [Build and run](#build-and-run)
- [Tests](#tests)
- [Download](#download)
- [Privacy](#privacy)
- [Limitations](#limitations)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [Changelog](#changelog)
- [License](#license)

## Screenshots

<p align="center">
  <img src="docs/screenshots/today.jpg" width="23%" alt="Today screen" />
  <img src="docs/screenshots/habits.jpg" width="23%" alt="Habits screen" />
  <img src="docs/screenshots/stats.jpg" width="23%" alt="Stats screen" />
  <img src="docs/screenshots/settings.jpg" width="23%" alt="Settings screen" />
</p>

Today, Habits, Stats and Settings (taken on a real phone).

## Features

- **Today**: a progress ring showing how many of today's habits are done, a greeting and the date, and one-tap check-off for each habit due today. A friendly empty state appears when there are no habits yet.
- **Habits**: add, edit and delete habits. Each habit has a name, an optional emoji, a colour, a schedule (every day, or chosen weekdays) and an optional daily reminder time.
- **History**: a month view per habit with previous and next month buttons, plus an overview of the last 12 weeks. Tap a past day or today to tick or un-tick it.
- **Streaks**: each habit shows its current and best streak. Days that are not scheduled never break a streak, and today stays open until the day ends.
- **Stats**: completion rate for the last 7 and 30 days, total check-ins, best streak per habit, and a bar chart of check-ins per day for the last 7 days. The chart is drawn with Compose Canvas, with no chart library.
- **Reminders**: one notification per habit at its chosen time, on its scheduled days only. Reminders use inexact alarms, so no special alarm permission is needed. They are set again after the phone restarts. Tapping a notification opens the app.
- **Settings**: export a JSON backup and import it again through the system file picker, reset all data (after a confirmation), and an About section showing the version.
- **Crash screen**: if the app crashes, a separate screen shows the stack trace so the problem can be reported.

## Tech stack

- Kotlin 1.9.24 and Jetpack Compose with Material 3
- Room 2.6.1 with KSP for local storage (`habits` and `checkins` tables; check-ins are keyed by habit and date)
- ViewModel with Kotlin Flows
- Navigation Compose with a bottom bar
- AlarmManager (`setAndAllowWhileIdle`), a notification channel and a boot receiver
- Storage Access Framework for backup files
- Pure domain logic (streaks, completion rates, weekday and reminder-time rules) in plain Kotlin, unit tested with JUnit 4
- Android Gradle Plugin 8.5.2, Gradle 8.10.2, Compose BOM 2024.06.00
- Min SDK 26, target SDK 34, package `com.arpit.habitstreak`

## Project structure

```
app/src/main/java/com/arpit/habitstreak/
├── CrashActivity.kt          crash screen (separate process)
├── CrashHandler.kt           catches uncaught exceptions
├── HabitStreakApplication.kt application setup
├── MainActivity.kt           single activity hosting Compose
├── data/                     Room entities, DAOs, database, repository, backup format
├── domain/                   streaks, stats, weekday and reminder-time logic (no Android classes)
├── reminders/                alarms, notification, reminder and boot receivers
└── ui/                       Compose screens, theme and view model

app/src/test/java/com/arpit/habitstreak/domain/   unit tests
```

## Permissions

The app asks for only two permissions, both declared in `AndroidManifest.xml`:

| Permission | Why it is needed |
| --- | --- |
| `POST_NOTIFICATIONS` | Shows the habit reminder notifications on Android 13 and newer. It is requested when you turn on a reminder. |
| `RECEIVE_BOOT_COMPLETED` | Lets the boot receiver set the reminders again after the phone restarts. |

The app does not request the internet permission, and it does not need storage permissions, because backups are saved and opened through the system file picker.

## Build and run

Requirements:

- Android Studio (recent version), or the Android SDK
- JDK 17

From the command line, in the project folder:

```
./gradlew assembleDebug        # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # runs the unit tests
```

In Android Studio, open the project folder and press Run to install the app on a device or emulator.

## Tests

The project has 43 JUnit 4 unit tests in three files:

- `StreaksTest`: current and best streaks, unscheduled days, today still being open, and the start date
- `DateLogicTest`: weekday and date parsing and formatting, weekday summaries, and the next reminder time
- `StatsTest`: day states, 7-day and 30-day completion rates, and today's progress

Run them with `./gradlew testDebugUnitTest`. The tests run on the JVM and do not need a device.

## Download

Download the latest debug APK: [apk/habit-streak-v1.0.0-debug.apk](https://github.com/raja-lab500/habit-streak/raw/main/apk/habit-streak-v1.0.0-debug.apk). It is a debug build, so to sideload it, allow installs from unknown sources on your phone when Android asks.

Debug build of version 1.0.0 (APK, for installing on Android devices):

[Download the v1.0.0 debug APK from Google Drive](https://drive.google.com/file/d/14SREffCCr2cHwWUPH-d0z8rkm_dvkQSh/view?usp=drivesdk)

To install, open the file on your phone and allow installing apps from this source when Android asks.

## Privacy

Everything stays on the device. The app has no internet permission and sends nothing anywhere. Backups are plain JSON files that you save wherever you choose.

## Limitations

- The app has not yet been tested on many devices or Android versions.
- There is no home-screen widget yet.
- Reminders use inexact alarms, so they can arrive a few minutes late, depending on the phone's power saving.

## Roadmap

These are ideas, not promises:

- Test on a wider range of devices and Android versions, and fix what turns up
- A home-screen widget showing today's progress
- More statistics on the Stats screen

## Contributing

Contributions are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first, and follow the [Code of Conduct](CODE_OF_CONDUCT.md). For security problems, see [SECURITY.md](SECURITY.md).

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## License

Released under the [MIT License](LICENSE).
