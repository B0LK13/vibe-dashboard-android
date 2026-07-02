# Product Requirements Document — Vibe Dashboard Android

## Overview

**Product name:** Vibe Dashboard Android

**One-liner:** A private, offline-first Android dashboard for tracking AI-assisted, flow-state programming sessions.

**Objective:** Ship a production-ready MVP that lets solo developers track sessions, view insights, manage goals, and export data — all locally on their device.

**Differentiation:** Offline-first storage, flow-state/mood context, on-device AI insights, Cyber-Zen OLED design.

**Magic moment:** Finishing a session and immediately seeing a personalized insight tied to weekly goals and trends.

**Success criteria:**
- `./gradlew test` passes.
- `./gradlew assembleRelease` succeeds.
- Release APK installs and preserves data on upgrade.
- Physical-device/emulator smoke test passes.
- No P0/P1 gaps remain.

## Technical Architecture

**Architecture:** Clean Architecture with MVVM. UI → ViewModel → UseCase → Repository → Room.

**Stack:**
- Kotlin + Jetpack Compose (Material 3)
- Hilt for dependency injection
- Room (SQLite) for persistence
- DataStore for preferences
- Kotlin Coroutines + Flow
- Vico for charts
- ML Kit GenAI Prompt API for on-device insights
- WorkManager for scheduled sync/tasks
- Glance for home-screen widget

**Repo structure:** See `README.md` and `DEVELOPMENT_PLAN.md`.

**Security:** All data stored locally. No network calls for core features. Cloud sync is stubbed and disabled for MVP.

**Cost estimate:** $0 for MVP (no backend, no paid services).

## Data Model

Key entities:
- `Session` — id, vibeType, preSessionMood, postSessionMood, startAt, endAt, durationMs, projectId, objectiveId, tags, notes.
- `Project` — id, name, description, packageName, status, createdAt, updatedAt.
- `Objective` — id, projectId, title, description, status, createdAt.
- `Blocker` — id, sessionId, category, description, timeLostMinutes.
- `BuildEvent` — id, projectId, outcome, type, durationMs, notes.
- `Note` — id, title, content, tags, createdAt, updatedAt.
- `Goal` — id, title, targetValue, currentValue, period, startAt, endAt.
- `Insight` — id, type, message, generatedAt.
- `AiPrompt` — id, content, category.

See domain model files for full definitions.

## API Specification

No external APIs for MVP. On-device ML Kit inference is local. Cloud sync endpoints are stubbed and not activated.

## User Stories

- As a developer, I want to start a session with one tap so I can get into flow quickly.
- As a developer, I want to tag my mood before/after a session so I can correlate mood with productivity.
- As a developer, I want to see a 90-day heatmap so I can visualize consistency.
- As a developer, I want to set daily/weekly goals so I can maintain momentum.
- As a developer, I want to export my data so I can keep a backup or move to another tool.

## Functional Requirements

| ID | Requirement | Priority | Acceptance Criteria |
|----|-------------|----------|---------------------|
| FR-001 | Start/pause/resume/stop session | P0 | UI reflects state; timer uses monotonic clock; survives process death. |
| FR-002 | Mood tagging | P0 | Pre/post mood selectable; persisted with session. |
| FR-003 | Session persistence | P0 | Active session restored after process death or reboot. |
| FR-004 | Dashboard | P0 | Heatmap, vibe/mood chart, productivity cards, insights visible. |
| FR-005 | Goals and streaks | P0 | Goals progress; streak counters; achievements unlock. |
| FR-006 | Journal / session history | P1 | List of sessions with details. |
| FR-007 | Vault / notes | P1 | Create/read/update/delete notes and prompts. |
| FR-008 | Objectives / projects | P1 | Projects and objectives linked to sessions. |
| FR-009 | Insights | P1 | Local AI or rule-based insights generated from sessions. |
| FR-010 | Export | P1 | JSON/CSV export to device storage. |
| FR-011 | Widget | P2 | Home-screen widget shows focus snapshot. |
| FR-012 | Morning brief | P2 | Optional brief shown on first launch of the day. |

## Non-Functional Requirements

- **Performance:** App cold start < 2s on mid-range device. No ANRs.
- **Security:** Data stored in app-private Room database. No network telemetry.
- **Accessibility:** Minimum touch target 48dp. Content descriptions on icons. Color contrast WCAG AA.
- **Scalability:** Handles 10,000 sessions locally without UI lag.

## UI/UX Requirements

Screens:
- **Tracker:** breathing ring, elapsed time, vibe selector, start/pause/stop, project/objective selectors.
- **Journal:** chronological list of sessions with detail view.
- **Vault:** notes/prompts list with add/edit.
- **Dashboard:** heatmap, charts, summary cards, insights.
- **Goals:** progress cards, streaks, achievements, add-goal dialog.
- **Objectives:** projects and objectives list.

States: empty, loading, error, populated.

See `docs/design.md` for design tokens (colors, typography, spacing, components).

## Auth Implementation

None for MVP.

## Payment Integration

None for MVP.

## Edge Cases & Error Handling

- Orphaned active session → `ValidateSessionsUseCase.repair()` closes or fixes.
- Negative duration → coerced to zero; flagged for repair.
- Future session → flagged for repair.
- ML Kit unavailable → insights fall back to rule-based generation.
- Export directory unavailable → show error and retry.

## Dependencies & Integrations

- AndroidX Core, Lifecycle, Activity, Compose, Navigation, Room, Hilt, WorkManager, DataStore, Glance.
- Vico for charts.
- ML Kit GenAI Prompt API.
- Gson for JSON serialization.

## Out of Scope

- WearOS release.
- Cloud sync activation.
- Team/enterprise features.
- Advanced AI coaching beyond local insights.
- In-app purchases or subscriptions.

## Open Questions

- Should the Journal screen allow in-line notes editing, or only view session details?
- Should the morning brief be opt-in or opt-out?
- Which export format is most useful for beta users (JSON, CSV, both)?
