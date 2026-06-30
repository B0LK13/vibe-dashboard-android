# Vibe Dashboard Android Implementation Report

Source assessment: [Project report](PROJECT_REPORT.md)  
Target outcome: lifecycle-safe native release with complete primary navigation and migration coverage.

## Baseline

Layered Room/Hilt/domain/Compose architecture, tracking, insights, charts, goals, streaks, achievements, and haptics exist. Nine distinct tests pass in debug/release variants and debug APK assembly succeeds.

## Work packages

| ID | Priority | Implementation | Deliverable | Validation |
| --- | --- | --- | --- | --- |
| VA-01 | P0 | Decide Journal release scope and implement it or remove/label incomplete navigation. | Coherent primary navigation. | Every tab has tested useful behavior. |
| VA-02 | P0 | Inject monotonic clock and add tracker state-machine tests for pause, resume, sleep, process death, timezone, and wall-clock changes. | Correct session timing. | Duration invariants hold across lifecycle fixtures. |
| VA-03 | P0 | Add Room migration tests from every exported schema and integrity checks after upgrade. | Verified database evolution. | All historical fixture DBs migrate without loss. |
| VA-04 | P0 | Run physical-device instrumentation for tracking, backgrounding, restoration, goals, haptics, and navigation. | Device QA record. | Critical user journey passes on target Android version. |
| VA-05 | P1 | Add ViewModel coroutine tests and Compose UI/accessibility tests. | Broader automated suite. | State and semantics tests cover all primary screens. |
| VA-06 | P1 | Configure signed release, R8 rules, install/upgrade/rollback, backup/export, and crash reporting policy. | Release pipeline. | Signed artifact installs and preserves data on upgrade. |

## Execution order

Resolve Journal scope, then harden timing and database migrations. Use those foundations for device tests before building release automation.

## Key decisions

- Elapsed duration derives from monotonic time while persisted timestamps retain wall-clock context.
- Database migrations never use destructive fallback in release builds.
- Release navigation contains no placeholder destinations.

## Release gate

Primary navigation is complete, timer/lifecycle and migration suites pass, physical-device critical journeys succeed, and a signed minified upgrade preserves data.

