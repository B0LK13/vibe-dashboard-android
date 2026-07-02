# Roadmap — Vibe Dashboard Android

## Phase A — Research & Spec Foundation (DONE)

- [x] Audit existing codebase and reports.
- [x] Generate and validate product idea.
- [x] Create product vision, PRD, and roadmap.
- [x] Write canonical project documents:
  - [x] `PRODUCT_SPECIFICATION.md`
  - [x] `MVP_GAP_ANALYSIS.md`
  - [x] `ROADMAP.md`
  - [x] `TEST_STRATEGY.md`
  - [x] `RELEASE_CHECKLIST.md`
  - [x] `EVIDENCE_LOG.md`

**Exit gate:** All P0/P1 gaps documented with acceptance criteria.

## Phase B — Core Hardening (DONE)

- [x] Commit all uncommitted changes with a clean Git history.
- [x] Investigate and address R8 Kotlin metadata warnings.
- [x] Strengthen tracker lifecycle tests (timezone, wall-clock jumps).
- [x] Verify Room migration tests cover schemas 1–11.
- [x] Run `./gradlew lint` and fix critical issues.

**Exit gate:** `./gradlew test` passes; `./gradlew assembleRelease` succeeds with no unexplained warnings; migration tests pass; clean working tree.

## Phase C — UI/UX & Accessibility Polish (DONE)

- [x] Ensure Journal screen has useful, testable behavior.
- [x] Ensure Vault screen has useful, testable behavior.
- [x] Add or strengthen Compose navigation tests.
- [x] Run accessibility review (touch targets, semantics, contrast).

**Exit gate:** All primary screens useful; Compose tests pass; accessibility lint clean.

## Phase D — Release Pipeline & Physical Device QA (DONE)

- [x] Build signed release APK.
- [x] Verify fresh install, upgrade, and data preservation (verified via `shizuku_loop.sh` on Pixel 10 Pro).
- [x] Create `auto_verify.sh` script.
- [x] Create `pixel_dev_loop.sh` script (emulator/Pixel smoke test).
- [x] Create `shizuku_loop.sh` script for on-device Shizuku testing.
- [x] Run physical-device smoke test (launch, monkey stress, reinstall verified on Pixel 10 Pro via Shizuku).
- [x] Finalize release notes and complete release checklist.

**Exit gate:** Signed APK installs; data preserves on upgrade; release checklist complete; `EVIDENCE_LOG.md` contains device QA record.

## Phase E — Live Development Telemetry (IN PROGRESS)

- [ ] Telemetry data layer: `TelemetryEvent` model, Room entity/DAO, migration 11→12, repository, DI.
- [ ] Telemetry ingestion: explicit broadcast receiver + WorkManager worker.
- [ ] Host-side Git collector: `scripts/telemetry-bridge/bridge.py` detects commits and sends envelopes.
- [ ] Stats integration: dashboard shows commits today, files changed, LOC from telemetry.
- [ ] Goal auto-progress: daily commit goal advances from Git events.
- [ ] Telemetry settings screen: opt-in toggles, source config, repo path.
- [ ] Tests: unit tests for aggregates/processing, migration test, broadcast instrumentation test, host-agent dry-run test.
- [ ] Update `PRODUCT_SPECIFICATION.md`, `RELEASE_NOTES.md`, and `MVP_GAP_ANALYSIS.md`.

**Exit gate:** `./gradlew test` and `./gradlew lint` pass; debug APK builds; host agent dry-run emits valid events; dashboard shows real Git data when agent is running.

## Stop Condition

Do not stop until:

- `MVP_GAP_ANALYSIS.md` contains no open P0/P1 items.
- `ROADMAP.md` has no incomplete MVP tasks.
- `RELEASE_CHECKLIST.md` is fully complete.
- The verification scripts report zero failures.
- All tests, lint, build, privacy, performance, UX, and release gates pass.
- The app can be shipped immediately as a production-ready MVP.
