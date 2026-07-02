# Release Notes — Vibe Dashboard Android

## 1.1.0 (Unreleased)

### Live Development Telemetry (opt-in, local-only)

- Added local-first telemetry core: `TelemetryEvent` domain model, Room entity, DAO, migration 11→12, repository, and DI wiring.
- Added `LogTelemetryEventUseCase` with duplicate suppression.
- Added ADB broadcast ingestion: `TelemetryBroadcastReceiver`, `ProcessTelemetryEventWorker`, and `TelemetryEventProcessor`.
- Added `GetTelemetrySummaryUseCase` to aggregate daily Git commits, files changed, insertions, and deletions.
- Dashboard now shows a "Today from telemetry" card with commits, files changed, +LOC, and -LOC.
- Added Telemetry settings screen and bottom-navigation entry.
- Added host-side Git telemetry bridge (`scripts/telemetry-bridge/`) that polls Git repos and sends normalized JSON envelopes to the app.

## 1.0.0

## Overview

Vibe Dashboard Android 1.0.0 is a privacy-first, offline Android companion for developers who use AI coding assistants. Track your flow-state sessions, understand your productivity patterns, manage goals, and keep a personal knowledge vault — all on your device.

## What's New

### Core Experience

- **Vibe Tracker**: Start, pause, resume, and stop coding sessions with one tap.
- **Mood Tagging**: Tag pre/post-session mood to correlate feeling with productivity.
- **Lifecycle-Safe Timer**: Uses a monotonic clock so process death, device sleep, timezone changes, and wall-clock jumps do not corrupt session duration.
- **Projects & Objectives**: Associate sessions with projects and objectives for richer context.
- **Blockers & Build Events**: Log what interrupted you and track build health.

### Insights & Goals

- **Dashboard**: 90-day activity heatmap, vibe/mood charts, productivity summary cards, and AI-generated insights.
- **Goals & Streaks**: Set daily/weekly/custom goals, track streaks, and unlock achievements.
- **Morning Brief**: Optional daily summary of your recent focus and trends.
- **Home-Screen Widget**: Glanceable focus snapshot without opening the app.

### Knowledge Vault

- **AI Prompt Journal**: Save, search, rate, and favorite prompts for reuse.
- **Knowledge Vault**: Store ADRs, notes, and snippets with tagging and search.
- **Export**: Back up your data to local device storage anytime.

### Design & Privacy

- **Cyber-Zen OLED Theme**: True-black backgrounds, neon purple/blue/mint accents, glassmorphism cards, and haptic feedback.
- **Offline First**: All core features work without network access.
- **No Telemetry**: No analytics, crash reporting, or cloud sync is enabled by default.

## Technical Highlights

- Kotlin + Jetpack Compose with Material 3.
- Clean Architecture: UI → ViewModel → UseCase → Repository → Room.
- Hilt dependency injection.
- Room migrations tested from schema 1 through 11.
- Signed release APK with R8/ProGuard shrinking.
- Automated verification via `auto_verify.sh`.

## Known Limitations

- Cloud sync is stubbed but not activated in this release.
- WearOS module exists but is not part of the MVP release.
- Physical-device QA requires a connected Android device or emulator; run `pixel_dev_loop.sh` when available.
- Some lint warnings remain (dependency versions, unused resources, third-party lint checks) but do not affect functionality.
- R8 emits Kotlin metadata parsing warnings during release builds because Kotlin 2.2.0 metadata is newer than R8 8.9 expects. These warnings are non-blocking and do not affect runtime behavior.

## Install Instructions

1. Download `app-release.apk` from the release assets.
2. Enable "Install unknown apps" for your file manager/browser.
3. Open the APK and install.
4. Launch Vibe Dashboard and start your first session.

## Verification

Run the automated verification pipeline:

```bash
./auto_verify.sh
```

For physical-device smoke testing:

```bash
./pixel_dev_loop.sh
```

## Support

- Repository: https://github.com/obra/superpowers (plugin) / project-specific repo
- Issues: file a GitHub issue with device model, Android version, and steps to reproduce.
