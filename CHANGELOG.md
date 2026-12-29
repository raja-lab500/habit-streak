# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project uses [Semantic Versioning](https://semver.org/).

## [1.0.0] - 2026-12-29

### Added

- Today screen with a progress ring, greeting, date and one-tap check-off for habits due today
- Habit management: add, edit and delete habits with a name, optional emoji, colour, schedule (every day or chosen weekdays) and optional daily reminder time
- History screen with a month view per habit (previous and next month buttons) and a 12-week overview; past days and today can be ticked or un-ticked
- Streaks: current and best streak per habit; unscheduled days do not break a streak, and today stays open until the day ends
- Stats screen: completion rate for the last 7 and 30 days, total check-ins, best streak per habit, and a 7-day bar chart
- Daily reminders per habit on scheduled days, using inexact alarms; reminders are set again after a restart, and tapping a notification opens the app
- Settings: export a JSON backup, import a backup, reset all data with confirmation, and an About section
- Crash screen that shows the stack trace when the app crashes
- Offline-first storage with Room; no internet permission

### Known limitations

- Not yet tested on a wide range of devices
- No home-screen widget
