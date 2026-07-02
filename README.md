# Vibe Dashboard Android

A privacy-first, offline Android companion for developers who use AI coding assistants. Track your flow-state sessions, understand your productivity patterns, manage goals, and keep a personal knowledge vault — all on your device.

## Features

- **Vibe Tracker** — start, pause, resume, and stop coding sessions with mood tagging.
- **Lifecycle-Safe Timer** — monotonic clock isolates sessions from process death, sleep, timezone changes, and wall-clock jumps.
- **Projects & Objectives** — associate sessions with projects and objectives.
- **Blockers & Build Events** — log interruptions and build outcomes.
- **Dashboard** — 90-day heatmap, vibe/mood charts, productivity summaries, and AI-generated insights.
- **Goals & Streaks** — daily/weekly/custom goals with streaks and achievements.
- **Morning Brief** — optional daily focus summary.
- **Knowledge Vault** — save ADRs, notes, and AI prompts with search and tagging.
- **Export** — back up your data to local device storage.
- **Home-Screen Widget** — glanceable focus snapshot.
- **Cyber-Zen OLED Theme** — true-black backgrounds, neon accents, glassmorphism, and haptics.

## Tech Stack

- Kotlin + Jetpack Compose (Material 3)
- Hilt for dependency injection
- Room (SQLite) for local persistence
- DataStore for preferences
- Kotlin Coroutines + Flow
- Vico for charts
- ML Kit GenAI Prompt API for on-device insights
- WorkManager for scheduled tasks
- Glance for home-screen widget

## Build & Test

```bash
./gradlew test            # unit tests
./gradlew lint            # lint
./gradlew assembleDebug   # debug APK
./gradlew assembleRelease # signed release APK
```

For a full automated verification pipeline:

```bash
./auto_verify.sh
```

## Install

1. Build or download `app/build/outputs/apk/release/app-release.apk`.
2. Enable "Install unknown apps" for your file manager/browser.
3. Install and launch Vibe Dashboard.

## Physical Device QA

With a connected Android device or emulator:

```bash
./pixel_dev_loop.sh
```

Over the network (e.g., ChromeOS Flex with ADB debugging enabled):

```bash
./pixel_dev_loop.sh 192.168.1.42
./pixel_dev_loop.sh chromeos-flex.local:5555
```

Wireless debugging / Shizuku pairing (Android 11+):

```bash
./pixel_dev_loop.sh --pair 192.168.1.42:42073 abcdefgh
./pixel_dev_loop.sh 192.168.1.42:5555
```

You can also set `ADB_HOST` instead of passing an argument.

### On-device Shizuku QA (no adb cable/network required)

If the device has Shizuku installed and `rish` is in PATH:

```bash
# Full smoke test: install, launch, monkey stress, reinstall
./shizuku_loop.sh
./shizuku_loop.sh debug

# UI automation: bottom navigation and tracker start
python3 shizuku_ui_test.py
```

## Project Structure

See `DEVELOPMENT_PLAN.md` for the original architecture overview.

## Release Notes

See `RELEASE_NOTES.md`.

## Privacy

- No telemetry or analytics by default.
- No network calls required for core features.
- All session/goal/insight data stays in the app-private Room database.
- Export is user-initiated.
