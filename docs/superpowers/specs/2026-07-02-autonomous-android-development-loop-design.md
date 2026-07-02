# Autonomous Closed End-to-End Android Development Loop

**Project:** Vibe Dashboard Android  
**Date:** 2026-07-02  
**Status:** Design approved for implementation  

## Mission

Move the Android product from its current advanced-beta state to a shippable MVP by running a continuous autonomous loop across research, validation, planning, design, implementation, testing, review, refinement, and release.

The loop stops only when no P0/P1 gaps remain, the release checklist is complete, and the application can be shipped immediately.

## Current State

Vibe Dashboard Android is a native Kotlin/Compose flow-state tracker built with:

- Kotlin + Jetpack Compose (Material 3)
- Hilt for dependency injection
- Room for local persistence
- Clean Architecture (UI → ViewModel → UseCase → Repository → Room)
- Vico for charts
- Coroutines + Flow for reactive data

Completed work (Phases 1–6): project scaffold, Cyber-Zen OLED theming, tracker with timer, mood tagging, data layer with Room migrations, dashboard with heatmap/charts/insights, goals/streaks/achievements, and haptics.

Known gaps from `PROJECT_REPORT.md` and `IMPLEMENTATION_REPORT.md`:

- Journal screen is less complete than other primary screens.
- Timer correctness under process death, sleep, timezone changes, and wall-clock shifts is not fully tested.
- Room migration tests are missing for exported schema versions.
- Physical-device instrumentation has not been run.
- Release signing, R8/ProGuard, install/upgrade/rollback, and backup/export policies are not verified.
- No Git repository exists.
- ViewModel, navigation, and Compose UI/accessibility test coverage is limited.

## Approach

Selected approach: **Phased Autonomous Loop**.

The full Karpathy-style autoresearch loop is executed, but it is broken into four gated phases so each phase delivers a concrete, verifiable milestone toward a shippable MVP. This keeps the autonomous loop thorough without losing focus or exhausting context.

Alternative approaches considered:

1. **Minimal Loop Hardening** — Only fix P0 gaps. Rejected because it skips the research/validation/release pipeline required for a truly shippable product.
2. **Full Autonomous Loop without Phases** — Run everything continuously. Rejected because the risk of context fragmentation and unbounded length is too high for a single session.

## Phase A — Research & Spec Foundation

### Goals

- Audit existing code, docs, and reports.
- Validate remaining MVP gaps with `idea-generator`, `idea-validator`, `brainstorming`, and `product-planner`.
- Produce or update the canonical project documents.

### Outputs

- `PRODUCT_SPECIFICATION.md` — refreshed product vision, target user, core value, and MVP feature set.
- `MVP_GAP_ANALYSIS.md` — list of P0/P1/P2/P3 gaps with acceptance criteria and owners.
- `ROADMAP.md` — sequenced tasks with phase assignments and exit gates.
- `TEST_STRATEGY.md` — unit, migration, ViewModel, Compose, instrumentation, and device QA plans.
- `RELEASE_CHECKLIST.md` — signing, shrinking, backup/export, privacy, docs, and rollout gates.
- `EVIDENCE_LOG.md` — running record of verification evidence.

### Exit gate

All P0/P1 gaps are documented with clear acceptance criteria, and the roadmap is approved for execution.

## Phase B — Core Hardening

### Goals

- Resolve Journal scope: either implement a useful journal screen or remove it from primary navigation.
- Make the session timer lifecycle-safe.
- Add database migration coverage.
- Expand domain/use case test coverage.

### Tasks

1. **Journal scope decision**
   - Option A: Implement a minimal session journal (list of past sessions with notes/mood).
   - Option B: Remove Journal from bottom navigation and redirect to Dashboard.
   - Decision is recorded in `MVP_GAP_ANALYSIS.md`.

2. **Timer lifecycle hardening**
   - Inject a monotonic clock abstraction into `VibeTrackerViewModel` and `TrackSessionUseCase`.
   - Add state-machine tests for: start, pause, resume, stop, process death + restoration, device sleep, timezone change, wall-clock jump forward/backward.
   - Ensure elapsed duration derives from monotonic time and persisted timestamps retain wall-clock context.

3. **Room migration tests**
   - Add migration tests from every exported schema in `app/schemas/`.
   - Verify data integrity after each migration.
   - Ensure release builds never use destructive fallback.

4. **Domain/use case tests**
   - Add tests for `ValidateSessionsUseCase`, `RegenerateInsightsUseCase`, `SeedDataUseCase`, and `GenerateInsightsUseCase`.

### Exit gate

- `./gradlew test` passes.
- All migration tests pass.
- Timer invariants hold across lifecycle fixtures.
- `EVIDENCE_LOG.md` records results.

## Phase C — UI/UX & Accessibility Polish

### Goals

- Finalize Journal functionality if it was kept.
- Add ViewModel, navigation, and Compose UI/accessibility tests.
- Run a design-system review for Cyber-Zen OLED consistency.

### Tasks

1. **ViewModel tests**
   - `VibeTrackerViewModel` with deterministic clock and coroutine scheduler.
   - `DashboardViewModel` with fake repositories.
   - `GoalsViewModel` with fake repositories.

2. **Compose/navigation tests**
   - Verify bottom navigation reaches every primary destination.
   - Verify tracker controls start/pause/stop and update UI state.
   - Verify goal creation flow.
   - Verify accessibility semantics (content descriptions, headings, touch targets).

3. **Design-system review**
   - Confirm OLED true-black backgrounds.
   - Confirm neon purple/blue/mint accents meet contrast requirements.
   - Confirm consistent rounded shapes, glassmorphism, and typography.

### Exit gate

- All primary screens have useful behavior.
- `./gradlew test` and `./gradlew connectedAndroidTest` (or emulator equivalent) pass.
- Accessibility lint is clean.

## Phase D — Release Pipeline & Physical Device QA

### Goals

- Establish version control.
- Configure signed release builds.
- Verify install, upgrade, rollback, and data preservation.
- Run physical-device (Pixel) or emulator instrumentation.
- Finalize release documentation.

### Tasks

1. **Initialize Git repository**
   - `git init` in project root.
   - Add `.gitignore` for Android/Gradle/Kotlin if missing.
   - Make initial commit.

2. **Release build configuration**
   - Configure release signing (keystore path from environment or project-local debug keystore for MVP).
   - Configure ProGuard/R8 rules for Hilt, Room, Compose, and Vico.
   - Enable/disable backup and define export policy.
   - Set `minSdk`, `targetSdk`, and version code/name.

3. **Release verification**
   - `./gradlew assembleRelease` succeeds.
   - Signed APK installs on target device/emulator.
   - Upgrade from debug/release preserves data.
   - Rollback behavior is documented.

4. **Physical device QA**
   - Tracker start/pause/stop.
   - Backgrounding and restoration.
   - Goal creation and progress updates.
   - Haptics feedback.
   - Navigation across all tabs.

5. **Release documentation**
   - `RELEASE_CHECKLIST.md` complete.
   - Release notes drafted.
   - Known limitations documented.

### Exit gate

- Signed release APK builds and installs.
- Data preserves on upgrade.
- `RELEASE_CHECKLIST.md` is fully complete.
- `EVIDENCE_LOG.md` contains device QA record.

## Mandatory Skill Sequence

For every lifecycle phase, apply the relevant skill as a required operating procedure:

1. `using-superpowers` — check available skills before every task.
2. `brainstorming` — explore product direction before coding.
3. `product-planner` — convert vision into prioritized MVP scope.
4. `idea-generator` + `idea-validator` — generate improvements and reject weak ideas.
5. `design-system` — enforce premium Android UX and Cyber-Zen OLED language.
6. `android-kotlin-development` — apply idiomatic Kotlin, Compose, Room, Hilt, and Clean Architecture.
7. `writing-plans` — break work into small executable tasks with exact files and verification steps.
8. `using-git-worktrees` — create isolated branches/worktrees for implementation.
9. `subagent-driven-development` — dispatch focused subagents for independent tasks.
10. `test-driven-development` — RED/GREEN/REFACTOR for every production change.
11. `systematic-debugging` + `debugging-strategies` — diagnose failures from evidence.
12. `requesting-code-review` + `receiving-code-review` — review every completed task.
13. `verification-before-completion` — never mark work complete without objective proof.
14. `build-loop-codex` / `build-loop-claude-code` / `build-loop-cursor` — use the active agent's build loop.
15. `launch-checklist` — verify release readiness.
16. `finishing-a-development-branch` — final checks, merge/PR, cleanup, evidence.

## Android Pixel Verification Loop

After design and planning for each task:

1. Write failing tests.
2. Implement production-quality code.
3. Run unit tests.
4. Run lint.
5. Build debug APK.
6. Install APK on Pixel/emulator.
7. Launch app.
8. Exercise feature on-device.
9. Parse logs, UI state, verification output, and performance metrics.
10. Self-correct up to seven times.
11. Record evidence in `EVIDENCE_LOG.md`.
12. Continue.

## Product Quality Gates

The product is not complete unless it has:

- Clear MVP value.
- Polished Android UX.
- Stable architecture.
- Passing tests.
- Passing lint.
- Passing Pixel loop.
- Offline-first behavior.
- Zero telemetry by default.
- Useful dashboard insights.
- Prompt intelligence.
- Project intelligence.
- Knowledge vault.
- Export functionality.
- Accessibility support.
- Performance validation.
- Release documentation.

## Stop Condition

Do not stop because the roadmap is empty, tests pass, the app builds, or a feature works once.

Stop only when:

- `MVP_GAP_ANALYSIS.md` contains no P0/P1 gaps.
- `ROADMAP.md` contains no incomplete MVP tasks.
- `RELEASE_CHECKLIST.md` is fully complete.
- The Pixel loop reports zero failures.
- All tests, lint, build, privacy, performance, UX, and release gates pass.
- The app can be shipped immediately as a production-ready MVP.

## Final Outcome

A shippable Android application that has moved through the complete autonomous lifecycle from idea to validated product, with documented evidence proving it is ready for real users.
