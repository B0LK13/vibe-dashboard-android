# Product Specification — Vibe Dashboard Android

## Target User

Solo Android and full-stack developers who use AI coding assistants daily, value privacy, and want to understand their own coding rhythms without employer-controlled or cloud-first tools.

## Core Value Proposition

A private, offline-first, visually polished Android dashboard that helps developers track AI-assisted coding sessions, understand productivity patterns, manage goals, and keep a personal knowledge vault — all on their device.

## MVP Feature Set

1. **Vibe Tracker**
   - Start/pause/resume/stop a session.
   - Select a vibe type (Deep Work, Learning, Debugging, etc.).
   - Tag pre/post-session mood.
   - Associate session with a project and objective.
   - Log blockers and build events during a session.
   - Survive process death, reboot, and clock changes using a monotonic clock.

2. **Journal / Session History**
   - List past sessions.
   - View session details (duration, vibe, mood, project, objective, blockers, build events).

3. **Dashboard**
   - 90-day activity heatmap.
   - Vibe/mood distribution chart.
   - Productivity summary cards.
   - Generated insights and weekly trends.
   - Morning brief (optional).

4. **Goals & Streaks**
   - Create daily/weekly/custom goals.
   - Track progress and streaks.
   - Unlock achievements.

5. **Objectives & Projects**
   - Create projects and link objectives.
   - Associate sessions with projects/objectives.
   - View project health summaries.

6. **Vault**
   - Store notes and AI prompts.
   - Tag and search notes.

7. **Insights**
   - Local AI-generated session reviews and insights.
   - Cloud fallback stubs present but not activated for MVP.

8. **Export**
   - Export data to local device storage (JSON/CSV).

9. **Widget**
   - Home-screen focus widget showing current session state or snapshot.

10. **Live Development Telemetry (opt-in, local-first)**
    - Optional host-side agent watches Git repositories on the developer machine.
    - Ingests commits, branch changes, and file/LOC statistics via explicit ADB broadcasts.
    - Updates Statistics, Goals, Objectives, Morning Brief, and Knowledge Vault automatically.
    - Telemetry is disabled by default and can be toggled per source.

11. **Theming & UX**
    - Cyber-Zen OLED true-black theme.
    - Neon purple/blue/mint accents.
    - Glassmorphism cards.
    - Haptic feedback.
    - Edge-to-edge UI.

## Out of Scope for MVP

- WearOS module release (the `wear/` module exists but is not part of the MVP).
- Cloud sync activation (stubs exist but are disabled).
- Host-side Gradle/ADB/AI telemetry collectors (Git collector is in scope; others are future iterations).
- Team/enterprise features.
- Advanced AI coaching beyond local insights.
- In-app purchases or subscriptions.

## Success Metrics

- `./gradlew assembleRelease` succeeds.
- `./gradlew test` passes.
- `./gradlew lint` is clean or only has non-blocking warnings.
- Physical-device/emulator smoke test passes.
- No P0/P1 gaps remain in `MVP_GAP_ANALYSIS.md`.
- `RELEASE_CHECKLIST.md` is fully complete.

## Tech Stack

- Kotlin + Jetpack Compose (Material 3)
- Hilt for dependency injection
- Room (SQLite) for persistence
- DataStore for preferences
- Kotlin Coroutines + Flow
- Vico for charts
- ML Kit GenAI Prompt API for on-device insights
- WorkManager for scheduled tasks
- Glance for home-screen widget

## Privacy & Offline-First Constraints

- No telemetry by default.
- No network calls for core features.
- Live telemetry is opt-in, local-only, and source-controllable.
- Telemetry events never include secrets, tokens, full diffs, or sensitive paths.
- All session/goal/insight/telemetry data stored in app-private Room database.
- Cloud sync is stubbed and disabled for MVP.
- Export is user-initiated and writes to device storage.
