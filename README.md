# Vibe Coding (Android)

A native Android app for AI-assisted, flow-state programming tracking.

## Completed Phases

### Phase 1 — Project Setup & Architecture
- Gradle Kotlin DSL project scaffold with wrapper.
- Hilt, Room, Navigation Compose, Vico charts, Coroutines + Flow.
- Clean Architecture with MVVM-ready structure.
- Domain models: `Session`, `VibeType`, `Mood`, `AiPrompt`, `ProductivityScore`, `Insight`, `Goal`, `Streak`.
- Room database, DAOs, entity mappers, repository interfaces + implementations.
- DI modules and base use cases.

### Phase 2 — Core UI & Theming
- Full "Cyber-Zen" Material 3 theme: OLED true-black background, neon purple/blue/mint accents.
- Custom typography and rounded shapes (16dp–24dp).
- Glassmorphism shared components: `GlassCard`, `GlowSurface`, `VibeChip`.
- Animated bottom navigation bar wired to `MainActivity`.
- Placeholder screens for Tracker / Journal / Dashboard / Goals with previews.

### Phase 3 — The Vibe Tracker
- `VibeTrackerViewModel` with timer, pause/resume, stop, and active-session restoration.
- `TrackerScreen` with animated breathing ring, elapsed time, vibe selector, pause/stop controls.
- `MoodTagBottomSheet` for pre/post-session mood tagging.
- Start/pause/stop flow wired to `TrackSessionUseCase` and `SessionRepository`.

### Phase 4 — Data Layer Polish
- Room schema export (`app/schemas/`) and migration `1 → 2` for the new `insights` table.
- `InsightRepository` + `InsightDao` + `InsightEntity`; insights persisted to Room.
- `SeedDataUseCase` plants default daily/weekly goals and sample AI prompts on first launch.
- `ValidateSessionsUseCase` detects orphaned active sessions, negative durations, and future sessions; includes a `repair()` routine.
- `RegenerateInsightsUseCase` for one-shot insights generation from session history.

### Phase 5 — Advanced Statistics & Charts
- `DashboardViewModel` aggregates heatmap, vibe/mood, and productivity data from sessions.
- `ActivityHeatmap` — GitHub-style 90-day contribution heatmap.
- `VibeMoodChart` — horizontal bar chart showing total minutes per vibe.
- `ProductivityCard` / `ProductivitySummaryRow` — sessions, total time, and average score cards.
- `InsightCard` and insights section on the dashboard.
- Dashboard screen wired to repositories and `RegenerateInsightsUseCase`.

### Phase 6 — Goals, Streaks & Polish
- `GoalsViewModel` calculates goal progress, streak counters, and a gamified achievement list.
- `GoalsScreen` with `StreakCard`, `FlameBadge`, `GoalProgressCard`, `AchievementCard`, and an add-goal bottom sheet (`AddGoalDialog`).
- `Haptics` utility wraps platform `Vibrator` feedback; wired to bottom navigation, tracker controls, vibe selection, goal creation, and goal deletion.
- Micro-interactions: animated metric values, pulsing streak flame, animated goal/achievement list placement, and smooth `LazyColumn` scrolling.

## Build Verification

On this ARM64 host, the debug APK builds successfully after configuring the Android SDK's `aapt2` to run under `qemu-x86_64` (the bundled build-tools are x86_64 binaries). The build override is set in `gradle.properties`:

```properties
android.aapt2FromMavenOverride=/root/Android/Sdk/build-tools/35.0.0/aapt2
```

Commands:

```bash
./gradlew assembleDebug   # ✅ builds app-debug.apk
./gradlew test            # ✅ unit tests pass
```

## Quick Start

1. Open `vibe-dashboard-android/` in Android Studio Ladybug or newer.
2. Sync Gradle.
3. Run `./gradlew assembleDebug` to build.
4. Run `./gradlew test` for unit tests.
5. Install `app/build/outputs/apk/debug/app-debug.apk` on a device or emulator.
