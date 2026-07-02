# Test Strategy — Vibe Dashboard Android

## Philosophy

Test-Driven Development (RED/GREEN/REFACTOR) for every production change. Never mark work complete without a failing test proving the gap, then the passing test proving the fix.

## Test Levels

### Unit Tests

- **Location:** `app/src/test/java/...`
- **Scope:** Pure functions, use cases, repository logic with fakes, ViewModels with deterministic clocks.
- **Examples:**
  - `ValidateSessionsUseCase` detects orphaned active sessions, negative durations, and future sessions.
  - `GenerateInsightsUseCase` aggregates session history correctly.
  - `VibeTrackerViewModel` handles start/pause/resume/stop and process-death restoration.
  - `DashboardViewModel` aggregates heatmap and productivity data.

### Migration Tests

- **Location:** `app/src/androidTest/java/.../data/local/migration/`
- **Scope:** Room migrations from every exported schema (1–11).
- **Requirement:** No destructive fallback in release builds.

### Compose / Navigation Tests

- **Location:** `app/src/androidTest/java/.../presentation/`
- **Scope:** Bottom navigation reaches every primary destination; tracker controls update UI state; goal creation flow works; accessibility semantics.
- **Tools:** Compose UI test framework, Hilt testing.

### Instrumentation / Device QA

- **Location:** Manual/device smoke test checklist + `pixel_dev_loop.sh`.
- **Scope:** Tracker lifecycle, backgrounding, restoration, goals, haptics, navigation, widget.
- **Device:** Physical Pixel preferred; emulator acceptable for CI.

## Verification Commands

```bash
./gradlew test
./gradlew connectedAndroidTest
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew lint
```

## Success Criteria

- All unit tests pass (debug and release variants).
- All migration tests pass.
- All Compose tests pass.
- Debug and release APKs build.
- Lint is clean or only has documented non-blocking warnings.
- Physical-device/emulator smoke test passes.

## Coverage Targets

- ViewModels: 80%+ line coverage.
- Use cases: 80%+ line coverage.
- Repositories: tested with in-memory Room or fakes.
- UI flows: at least one test per primary screen.
