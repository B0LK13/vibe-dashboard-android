# MVP Gap Analysis — Vibe Dashboard Android

## P0 — Must resolve before release

| ID | Gap | Acceptance Criteria | Phase | Status |
|----|-----|---------------------|-------|--------|
| GAP-001 | Uncommitted changes in working tree | All changes committed to Git with clear messages; clean working tree | B | done |
| GAP-002 | R8 Kotlin metadata warnings | Warnings investigated; runtime behavior verified; no release crashes | B | done |
| GAP-003 | Tracker lifecycle edge cases | Monotonic clock tests cover process death, sleep, timezone, wall-clock jumps | B | done |
| GAP-004 | Room migration coverage | Migration tests exist for every exported schema (1–11); no destructive fallback in release | B | done |
| GAP-005 | Physical-device/emulator QA | Smoke test passes for tracker, goals, navigation, haptics, backgrounding | D | partial: launch/monkey/reinstall/navigation verified; tracker/goals/haptics/widget explicit verification pending |
| GAP-006 | Signed release install/upgrade | Release APK installs fresh and upgrades while preserving data | D | done via shizuku_loop.sh |

## P1 — Should resolve before release

| ID | Gap | Acceptance Criteria | Phase | Status |
|----|-----|---------------------|-------|--------|
| GAP-007 | Lint cleanliness | `./gradlew lint` passes or only has documented non-blocking warnings | B | done |
| GAP-008 | Journal/Vault completeness | Every bottom-nav screen has useful, testable behavior | C | done |
| GAP-009 | Compose navigation tests | All primary destinations reachable via automated tests | C | done |
| GAP-010 | Accessibility review | Touch targets ≥48dp, content descriptions, contrast WCAG AA | C | done |
| GAP-011 | Release build verification | Signed release APK builds, launches, and does not crash | D | done |
| GAP-012 | Automated verification scripts | `auto_verify.sh` and `pixel_dev_loop.sh` exist and run successfully | D | done; `shizuku_loop.sh` added |

## Phase E — Live Development Telemetry (NEW)

| ID | Gap | Acceptance Criteria | Phase | Status |
|----|-----|---------------------|-------|--------|
| GAP-020 | Telemetry data layer | `TelemetryEvent` domain model, Room entity/DAO, migration 11→12, repository, DI, migration test | E | done |
| GAP-021 | Telemetry ingestion | Explicit broadcast receiver + WorkManager worker persist events from host agent | E | done |
| GAP-022 | Git host agent | `scripts/telemetry-bridge/bridge.py` detects commits and sends valid envelopes | E | done |
| GAP-023 | Stats from telemetry | Dashboard shows commits today, files changed, and LOC from telemetry | E | done |
| GAP-024 | Goals from telemetry | Daily commit goal auto-progresses from Git events | E | deferred; not implemented in this slice |
| GAP-025 | Telemetry settings UI | Opt-in toggle, source toggles, repo path config, Compose UI test | E | done |
| GAP-026 | Telemetry tests | Unit tests for aggregates/processing, broadcast instrumentation test, host-agent dry-run test | E | partial: unit tests pass; connected/broadcast instrumentation test not run (no device) |

## P2 — Nice to have

| ID | Gap | Acceptance Criteria | Phase | Status |
|----|-----|---------------------|-------|--------|
| GAP-013 | CI pipeline | GitHub Actions runs unit tests and builds on push | D | done |
| GAP-014 | WearOS polish | Wear module builds and runs (not part of MVP release) | D | build verified; runtime pending Wear device |

## P3 — Future

- Cloud sync as optional paid feature.
- Team/enterprise analytics.
- Advanced AI coaching and recommendations.
- iOS/web companion.

## Notes

- The project is an advanced beta with extensive features already implemented.
- `./gradlew test` and `./gradlew assembleRelease` already succeed.
- The biggest remaining risks are release runtime verification, physical-device QA, and ensuring the working tree is clean and well-documented.
