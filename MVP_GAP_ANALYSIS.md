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
