# SWARM DIRECTIVE: Autonomous Lifecycle + Live Dev Telemetry

Mission: continue the closed-loop Android development lifecycle for `vibe-dashboard-android` and integrate live development statistics as a first-class MVP capability.

## Operating Loop

Run continuously until shippable MVP:

1. Inspect repo, architecture, current screens, persistence, and build state.
2. Create/update PRP, implementation plan, risks, acceptance criteria, and task board.
3. Implement smallest valuable increment.
4. Run format, lint, unit tests, build, and app smoke test.
5. Review against UX screenshots, MVP goals, and data correctness.
6. Fix regressions.
7. Commit atomic changes with clear messages.
8. Repeat until all MVP acceptance criteria pass.

## Core Feature: Live Development Telemetry

Build a local-first telemetry engine that auto-ingests real development activity without manual session logging.

### Required data sources

Implement in this priority order:

1. **Git telemetry**
   - commits
   - branches
   - changed files
   - LOC added/removed
   - active repository
   - latest commit metadata
   - daily/weekly contribution counts

2. **Gradle / Android build telemetry**
   - build started
   - build succeeded
   - build failed
   - duration
   - task name
   - error summary when available

3. **ADB / device telemetry**
   - connected devices
   - emulator/device status
   - app install/deploy events
   - logcat crash signals

4. **AI coding telemetry**
   - Claude Code sessions
   - Gemini CLI usage
   - Codex/Cursor activity where detectable
   - prompts count if logs are available
   - generated/modified files when inferable

5. **Objective telemetry**
   - link objectives to repo paths, issues, branches, commits, or PRs
   - auto-update objective progress from matching activity

## Architecture Requirements

Use clean, modular boundaries:

```text
app/
  data/
    telemetry/
      TelemetryEvent.kt
      TelemetrySource.kt
      TelemetryRepository.kt
      LocalTelemetryStore.kt
      GitTelemetryCollector.kt
      GradleTelemetryCollector.kt
      AdbTelemetryCollector.kt
      AiTelemetryCollector.kt
  domain/
    telemetry/
      ObserveLiveStatsUseCase.kt
      GenerateMorningBriefUseCase.kt
      CalculateDevScoreUseCase.kt
      UpdateObjectiveProgressUseCase.kt
  ui/
    stats/
    goals/
    objectives/
    vault/

Use Room for persistence, Kotlin Flow for live updates, WorkManager for background ingestion, and dependency injection where the project already supports it.

Event Model

Create a normalized event schema:

data class TelemetryEvent(
    val id: String,
    val timestamp: Instant,
    val source: TelemetrySource,
    val type: String,
    val repoPath: String?,
    val projectId: String?,
    val durationMs: Long?,
    val status: String?,
    val title: String?,
    val summary: String?,
    val metadataJson: String
)

Minimum event types:

git.commit.created
git.branch.changed
git.files.changed
gradle.build.started
gradle.build.succeeded
gradle.build.failed
adb.device.connected
adb.deploy.succeeded
adb.deploy.failed
ai.session.detected
ai.prompt.detected
objective.progress.updated
vault.note.generated

Screen Integration

Stats screen

Replace empty stats with live aggregates:

sessions

total coding time

average score

build success rate

commits today

files changed

AI prompts detected

deploy count

activity heatmap

weekly trends

flow analysis


Goals screen

Auto-progress goals from telemetry:

Daily AI prompting

Weekly all vibes

Build/deploy goals

Commit streaks

Deep work goals


Objectives screen

Add automatic progress sync:

objective linked to repo/branch/path

progress based on commits, builds, PRs, checklist completion

status auto-suggested: Not Started, In Progress, Done, Blocked


Knowledge Vault

Auto-create candidate notes from:

build failures and fixes

crash logs

AI-generated architecture decisions

repeated debugging patterns

important commits


Notes must be user-reviewable before permanent save.

MVP Acceptance Criteria

The MVP is complete only when:

App builds successfully.

Existing screens remain functional.

Git telemetry works locally.

Stats screen shows real data from at least one repository.

Goals can progress automatically from telemetry.

Objectives can link to repo activity.

Morning Brief generates from yesterday’s telemetry.

Telemetry works offline-first.

No secrets are stored in plaintext.

All new logic has tests.

README explains setup and supported integrations.


Swarm Roles

Architect Agent

Owns architecture, PRP, data model, integration boundaries, and risk control.

Android Agent

Implements Kotlin, Room, Flow, WorkManager, Compose UI, and permissions.

Telemetry Agent

Builds collectors for Git, Gradle, ADB, and AI logs.

QA Agent

Runs tests, validates data accuracy, checks edge cases, and prevents regressions.

UX Agent

Keeps the screenshots’ dark cyber aesthetic intact while improving empty states and live-data feedback.

Release Agent

Maintains changelog, README, setup docs, build artifacts, and final MVP readiness checklist.

Execution Rules

Do not rewrite the whole app.

Preserve existing UI style.

Prefer local-first telemetry before cloud sync.

Prefer deterministic parsers over fragile scraping.

Every collector must fail gracefully.

Every data source must be optional.

Never block the app if telemetry fails.

Never ingest secrets, tokens, private keys, or .env values.

Redact sensitive paths and credentials in logs.

Keep commits small and reviewable.

After each loop, report:

what changed

tests run

risks

next action



First Sprint

Implement this now:

1. Repository selector.


2. GitTelemetryCollector using local repo path.


3. Room telemetry event storage.


4. Live Stats aggregates.


5. Stats screen wired to real Git data.


6. Daily/weekly goal auto-progress from Git activity.


7. Morning Brief generated from yesterday’s Git telemetry.


8. Tests for parser, repository, and aggregate calculations.



Deliverable: a working MVP slice where opening/selecting a repo automatically populates Stats, Goals, and Morning Brief with real development data.
