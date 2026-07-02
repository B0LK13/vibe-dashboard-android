# Live Development Telemetry Design

> **Status:** Implemented (MVP slice)  
> **Date:** 2026-07-02  
> **Scope:** Transform Vibe Dashboard Android from a manual session tracker into a local-first AI Developer Intelligence Platform by ingesting real development activity and updating Stats, Goals, Objectives, Morning Brief, and Knowledge Vault automatically.  
> **MVP scope delivered:** Git telemetry ingestion, dashboard stats, telemetry settings UI, host-side bridge, unit tests.  
> **Deferred to follow-up:** goal/objective auto-progress from telemetry, vault note auto-suggestions, Morning Brief enrichment, Gradle/ADB/AI collectors.

---

## 1. Overview

The current app requires the user to press **Start Session** and manually log activity. The goal is to eliminate that friction by adding a **local-first telemetry engine** that observes the developer's actual work—Git commits, Gradle builds, ADB deployments, and AI assistant usage—and derives sessions, productivity metrics, goal progress, objective updates, and vault notes without manual input.

The engine is split into two pieces:

1. **In-app telemetry core** (Kotlin/Room/Flow/WorkManager) — stores events, aggregates them, and feeds the existing UI.
2. **Host-side telemetry agent** (Python, runs on the developer machine) — watches host tools that an Android app cannot access directly (Android Studio, Gradle, Claude Code, `adb`, Git repositories on disk) and pushes events to the app over ADB.

Both pieces are **opt-in, offline-first, and privacy-preserving**. No data leaves the device/host pair unless the user explicitly exports it.

---

## 2. Goals

- **Primary:** Eliminate manual session logging by automatically ingesting development activity.
- **Stats:** Show real commits, builds, deployments, AI prompts, and focus time.
- **Goals:** Progress daily/weekly goals from telemetry (commits, builds, deep-work blocks).
- **Objectives:** Link objectives to repo paths/branches and auto-update progress.
- **Morning Brief:** Generate a daily summary from yesterday's telemetry.
- **Knowledge Vault:** Auto-suggest notes from build failures, crash signals, and repeated AI prompts.
- **Non-goals for this phase:**
  - Cloud sync or network analytics.
  - A full IntelliJ/Android Studio plugin.
  - Collecting source code diffs, tokens, credentials, or `.env` values.
  - Replacing the manual tracker (it remains available as a fallback).

---

## 3. Constraints

- Offline-first. No network calls for core features.
- Local data only. Event payloads must not include secrets, tokens, full diffs, or sensitive paths.
- Fail gracefully. Missing Git, ADB, or the host agent must not crash the app or block the UI.
- Follow existing Clean Architecture: domain models → repository interfaces → data implementations → DI modules.
- Preserve existing Room migration policy: every schema change needs a migration and a test.
- Keep every telemetry source optional and user-controllable.

---

## 4. Approaches Considered

### Approach A — In-app collectors only

The Android app uses JGit and Storage Access Framework to read Git repos directly on the device, and file watchers for on-device build logs.

- **Pros:** Self-contained; no host process.
- **Cons:** Cannot observe host tools (Android Studio, Gradle on host, Claude Code); severely limited by scoped storage on modern Android; cannot watch `adb` or emulator events.
- **Verdict:** Insufficient for an AI Developer Intelligence Platform.

### Approach B — Host-side agent + socket bridge

A companion agent runs on the developer machine, collects events, and streams them to the app over an ADB-forwarded TCP socket.

- **Pros:** Can observe all host tools; robust streaming; works with emulator and physical devices.
- **Cons:** Requires a foreground service and persistent socket in the app; more complex; needs notification channel.
- **Verdict:** Over-engineered for the first MVP slice.

### Approach C — Host-side agent + explicit ADB broadcast (hybrid)

A lightweight Python agent runs on the host, collects events, and sends them to the app as explicit broadcast intents via `adb shell am broadcast`. The app stores and processes events with WorkManager. Future sources can be added without changing the ingestion plumbing.

- **Pros:** Simple, works while the app is backgrounded, no foreground service, no network, easy to extend.
- **Cons:** Payload size limited to ~1 MB per event (fine for telemetry events); requires ADB-connected device/emulator.
- **Verdict:** **Recommended for the MVP.** It balances capability and simplicity, and it keeps the app offline-first.

### Approach D — Hybrid in-app + host agent

Use the host agent for host-side sources (Git, Gradle, ADB, AI), and keep in-app collection for device-local signals (AI router events, manual sessions, widget interactions).

- **Pros:** Flexible; covers the most data; future host tools just need a new collector script.
- **Cons:** Slightly more components than C alone.
- **Verdict:** This is the long-term shape. The first implementation will start with Approach C and leave hooks for in-app collectors.

---

## 5. Architecture

```text
Developer machine (host)                Android device/emulator
┌─────────────────────────────┐         ┌──────────────────────────────┐
│  telemetry-bridge/bridge.py │  ADB    │  TelemetryBroadcastReceiver  │
│  ├─ git_collector.py        │  broadcast │  (explicit intent)        │
│  ├─ gradle_collector.py     │ ──────> │  TelemetryEventProcessor     │
│  ├─ adb_collector.py        │         │  LogTelemetryEventUseCase    │
│  └─ ai_collector.py         │         │  TelemetryRepository (Room)  │
└─────────────────────────────┘         │  ├─ Stats aggregates         │
                                        │  ├─ Goal progress updater    │
                                        │  ├─ Objective sync           │
                                        │  ├─ Morning Brief generator  │
                                        │  └─ Vault note suggestions   │
                                        └──────────────────────────────┘
```

### Data flow

1. Host agent polls/tails a data source and produces a normalized `TelemetryEvent` JSON.
2. Agent calls `adb shell am broadcast -n com.vibecoding.android/.telemetry.TelemetryBroadcastReceiver --es event_json <json>`.
3. Receiver validates, enqueues a `ProcessTelemetryEventWorker` via WorkManager, and returns.
4. Worker maps the event to the domain model, writes it to Room, and triggers downstream use cases.
5. Existing ViewModels observe repository Flows and refresh the UI automatically.

---

## 6. Data Model

### Domain model

```kotlin
// domain/model/TelemetrySource.kt
enum class TelemetrySource { GIT, GRADLE, ADB, AI, MANUAL, SYSTEM }

// domain/model/TelemetryEvent.kt
data class TelemetryEvent(
    val id: String,               // UUID v4
    val timestamp: Instant,       // event wall-clock time (UTC)
    val source: TelemetrySource,
    val type: String,             // source-specific event type
    val repoPath: String?,        // local repo path, redacted
    val projectId: Long?,         // linked Vibe project, if known
    val durationMs: Long?,        // for build/session events
    val status: String?,          // e.g., success / failure / in_progress
    val title: String?,           // short human-readable label
    val summary: String?,         // longer description
    val payloadJson: String       // opaque, source-specific metadata
)
```

### Room entity

```kotlin
// data/local/entity/TelemetryEventEntity.kt
@Entity(tableName = "telemetry_events")
data class TelemetryEventEntity(
    @PrimaryKey val id: String,
    val timestampEpochMillis: Long,
    val source: String,
    val type: String,
    val repoPath: String?,
    val projectId: Long?,
    val durationMs: Long?,
    val status: String?,
    val title: String?,
    val summary: String?,
    val payloadJson: String,
    val processed: Boolean = false
)
```

### Minimum event types

| Source | Type | Meaning |
|--------|------|---------|
| `GIT` | `git.commit.created` | A commit was made |
| `GIT` | `git.branch.changed` | Checked out a branch |
| `GIT` | `git.files.changed` | File change stats for a commit |
| `GRADLE` | `gradle.build.started` | Build started |
| `GRADLE` | `gradle.build.succeeded` | Build succeeded |
| `GRADLE` | `gradle.build.failed` | Build failed |
| `ADB` | `adb.device.connected` | Device/emulator connected |
| `ADB` | `adb.deploy.succeeded` | App installed/deployed |
| `ADB` | `adb.deploy.failed` | Deploy failed |
| `AI` | `ai.session.detected` | AI assistant session active |
| `AI` | `ai.prompt.detected` | Prompt sent to AI assistant |
| `SYSTEM` | `objective.progress.updated` | Objective progress changed |
| `SYSTEM` | `vault.note.generated` | Vault note candidate created |

### Privacy rules

- Never send full diff contents, patch bodies, or source code.
- Redact user home directory and any path containing `.ssh`, `.gnupg`, `.aws`, `.env`, or `credentials`.
- Do not collect remote URLs, auth tokens, or author email addresses.
- The host agent runs locally and does not open any outbound network connection.

---

## 7. Ingestion API

### Explicit broadcast contract

**Action:** none (explicit component invocation)  
**Component:** `com.vibecoding.android.data.telemetry.TelemetryBroadcastReceiver`  
**Extra key:** `event_json`  
**Value:** JSON string representing a telemetry envelope:

```json
{
  "id": "uuid",
  "timestamp": "2026-07-02T12:00:00Z",
  "source": "GIT",
  "type": "git.commit.created",
  "repoPath": "~/projects/my-app",
  "projectId": null,
  "durationMs": null,
  "status": null,
  "title": "fix: handle null pointer",
  "summary": "1 file changed, 12 insertions(+), 3 deletions(-)",
  "payloadJson": "{\"filesChanged\":1,\"insertions\":12,\"deletions\":3}"
}
```

**ADB command example:**

```bash
adb shell am broadcast -n com.vibecoding.android/\
  com.vibecoding.android.data.telemetry.TelemetryBroadcastReceiver \
  --es event_json '<json>'
```

### Receiver behavior

1. Extract `event_json`.
2. Validate JSON schema (required fields present, source/type allowed).
3. Enqueue `ProcessTelemetryEventWorker` with the JSON as input.
4. Call `goAsync()` if processing needs more than a few milliseconds; WorkManager handles the rest.

---

## 8. Host-side Agent

Location: `scripts/telemetry-bridge/`

### Components

- `bridge.py` — entry point, config loader, scheduler, ADB sender.
- `collectors/git_collector.py` — polls `git log`/`git status` for commits and branch changes.
- `collectors/gradle_collector.py` — tails Gradle build output or scans build scan JSON for build events.
- `collectors/adb_collector.py` — tails `adb logcat` for crashes and `adb devices` for connect/disconnect.
- `collectors/ai_collector.py` — stubs for Claude Code, Gemini CLI, Codex/Cursor log detection.
- `README.md` — setup, usage, and privacy notes.

### Responsibilities

- Read only local data sources the user configures.
- Normalize every event to the envelope schema.
- Redact sensitive paths before sending.
- Batch and deduplicate events.
- Send via ADB explicit broadcast.
- Exit cleanly and never retry forever if ADB is unavailable.

### MVP scope for host agent

- **Git:** detect new commits, branch changes, file/LOC stats for one or more configured repos.
- **Gradle:** detect build start/success/failure by tailing `~/.gradle/daemon/<version>/registry.log` or a user-supplied build log path.
- **ADB:** detect device connect/disconnect and app install success/failure by tailing `adb logcat` for `ActivityManager`/`PackageManager` messages.
- **AI:** stub that prints a warning that AI log detection is not yet implemented.

---

## 9. In-app Processing

### New modules

| Layer | Files |
|-------|-------|
| Domain | `domain/model/TelemetryEvent.kt`, `domain/model/TelemetrySource.kt` |
| Domain | `domain/repository/TelemetryRepository.kt` |
| Domain | `domain/usecase/LogTelemetryEventUseCase.kt`, `domain/usecase/GetTelemetrySummaryUseCase.kt`, `domain/usecase/UpdateGoalsFromTelemetryUseCase.kt`, `domain/usecase/UpdateObjectivesFromTelemetryUseCase.kt`, `domain/usecase/GenerateMorningBriefFromTelemetryUseCase.kt`, `domain/usecase/AutoSuggestVaultNotesUseCase.kt` |
| Data | `data/local/entity/TelemetryEventEntity.kt`, `data/local/dao/TelemetryEventDao.kt` |
| Data | `data/repository/TelemetryRepositoryImpl.kt` |
| Data | `data/telemetry/TelemetryBroadcastReceiver.kt`, `data/telemetry/TelemetryEventProcessor.kt`, `data/telemetry/ProcessTelemetryEventWorker.kt` |
| DI | extend `di/DatabaseModule.kt`, `di/RepositoryModule.kt`; add `di/TelemetryModule.kt` |
| UI | add telemetry opt-in/settings screen and wire existing Stats/Goals/Objectives/Vault/Dashboard ViewModels |

### Aggregation rules (MVP)

- **Commits today:** count `git.commit.created` events since local midnight.
- **Files changed today:** sum `filesChanged` from Git payload.
- **LOC today:** sum `insertions` and `deletions` separately.
- **Build success rate:** `gradle.build.succeeded / (succeeded + failed)` over last 7 days.
- **Average build time:** mean `durationMs` of `gradle.build.succeeded` over last 7 days.
- **Deploy count:** count `adb.deploy.succeeded` today.
- **AI prompts detected:** count `ai.prompt.detected` today.
- **Activity heatmap:** fill cells with commit/build/AI minute buckets; fallback to session data when telemetry absent.

### Goal auto-progress

- Daily commit goal: progress += commits today.
- Weekly build goal: progress += successful builds this week.
- Deep-work goal: if a coding session is detected from telemetry (commits/builds within a 10-minute idle window), create or advance a daily deep-work goal.

### Objective sync

- Each `Objective` optionally stores a `repoPath` and branch/path matcher.
- When a matching `git.commit.created` arrives, increment objective progress and suggest status updates (`In Progress` → `Done` when progress ≥ 100%).

### Morning Brief

- Enrich the existing `GenerateMorningBriefUseCase` with telemetry summaries: commits, builds, deployments, AI prompts, objective progress, vault note candidates.
- Keep the prompt local-only (on-device ML Kit or no AI if unavailable).

### Vault auto-suggest

- Failed Gradle builds → candidate debug note.
- ADB crash signals → candidate crash note.
- Repeated `ai.prompt.detected` with similar titles → candidate learning note.
- Candidates are stored with `isCandidate = true` and shown in Vault for user approval before permanent save.

---

## 10. UI Changes

### New screen

- **Telemetry Settings** (`presentation/screens/TelemetrySettingsScreen.kt`)
  - Toggle telemetry collection on/off.
  - Toggle each source (Git, Gradle, ADB, AI).
  - Configure watched repo paths and build log path.
  - Show host-agent connection status / last event received.
  - Link to host-agent README.

### Bottom bar

- Add `telemetry` route to `Screen` and `VibeBottomBar` (optional; can also live under Settings). Decision: place it as a top-level route for MVP visibility.

### Existing screens

- **Dashboard:** replace heatmap/session-only aggregates with telemetry-aware aggregates.
- **Goals:** show auto-progress indicator and source badges.
- **Objectives:** show linked repo/path and auto-updated progress.
- **Vault:** show candidate notes section.
- **Morning Brief:** include telemetry-derived bullet points.

---

## 11. Testing Strategy

- **Unit tests:**
  - `TelemetryEventProcessorTest` — maps envelopes to domain events.
  - `GetTelemetrySummaryUseCaseTest` — computes aggregates correctly.
  - `UpdateGoalsFromTelemetryUseCaseTest` — advances goal progress from events.
  - `UpdateObjectivesFromTelemetryUseCaseTest` — matches repo/path and updates status.
  - `GenerateMorningBriefFromTelemetryUseCaseTest` — enriches brief with telemetry.
  - `AutoSuggestVaultNotesUseCaseTest` — creates candidates from failures/crashes.
- **Migration test:** add `MIGRATION_11_12` test in `MigrationTest.kt`.
- **Broadcast test:** instrumentation test that sends an explicit broadcast and asserts the event is persisted.
- **Host agent test:** shell test that runs `bridge.py --dry-run` against the project repo and validates output JSON schema.
- **Compose UI test:** add telemetry settings screen to `ComposeContentTests.kt`.

---

## 12. Risks & Mitigations

| Risk | Mitigation |
|------|------------|
| Android app cannot access host tools | Use a host-side agent; keep in-app collection for device-local signals. |
| Scoped storage blocks repo access on device | Host agent reads repos on the host; app only receives derived events. |
| Broadcast payload size limits | Events are small by design; large payloads are rejected and logged. |
| ADB unavailable on user machine | Telemetry is optional; app degrades to manual mode gracefully. |
| Secrets in paths/payloads | Redact before sending; validate schema; never collect full diffs or tokens. |
| Schema drift between host agent and app | Version the envelope schema; receiver rejects unknown versions. |
| Battery/performance from polling | Use WorkManager with battery-aware constraints; host agent uses file-system events where possible. |

---

## 13. Open Decisions

None. The following decisions are locked for this phase:

- Host agent is written in Python and lives under `scripts/telemetry-bridge/`.
- Ingestion uses explicit ADB broadcasts.
- First source to ship is **Git**; Gradle/ADB/AI follow in subsequent iterations.
- Telemetry is opt-in and disabled by default.
- All event data stays local; cloud sync remains stubbed.

---

## 14. Related Documents

- `PRODUCT_SPECIFICATION.md` — updated to include telemetry as an opt-in MVP feature.
- `MVP_GAP_ANALYSIS.md` — new P0/P1 gaps added for telemetry build-out.
- `ROADMAP.md` — Phase E added for live telemetry.
- `data-integration-plan.md` — aspirational full platform vision.
- `swarm-direction.md` — original swarm directive.
