# Product Roadmap — Vibe Dashboard Android

## Build Philosophy

- Ship working increments; no phase leaves the app broken.
- TDD for every production change.
- Verification before completion: tests, lint, build, device QA.
- Ruthlessly cut scope to reach a shippable MVP.

## Phase A — Research & Spec Foundation (DONE)

- [x] **TASK-001** — Audit existing codebase and reports.
  Files: `README.md`, `DEVELOPMENT_PLAN.md`, `PROJECT_REPORT.md`, `IMPLEMENTATION_REPORT.md`.
  Notes: Discovered project is advanced beta with tracker, dashboard, goals, vault, objectives, AI insights, widget.

- [x] **TASK-002** — Generate and validate product idea.
  Files: `docs/product-idea.md`, `docs/validation-report.md`.
  Notes: Verdict is Strong; risks are distribution, habit displacement, and scope creep.

- [x] **TASK-003** — Create product vision, PRD, and roadmap.
  Files: `docs/VISION.md`, `docs/product-vision.md`, `docs/prd.md`, `docs/product-roadmap.md`.
  Notes: Locked MVP scope.

- [x] **TASK-004** — Create canonical project documents.
  Files: `PRODUCT_SPECIFICATION.md`, `MVP_GAP_ANALYSIS.md`, `ROADMAP.md`, `TEST_STRATEGY.md`, `RELEASE_CHECKLIST.md`, `EVIDENCE_LOG.md`.
  Notes: These drive the autonomous loop.

## Phase B — Core Hardening

- [ ] **TASK-005** — Commit all uncommitted changes with a clear history.
  Files: Git repository.
  Notes: Current working tree has extensive uncommitted additions/modifications.

- [ ] **TASK-006** — Address R8 Kotlin metadata warnings.
  Files: `app/build.gradle.kts`, `gradle.properties` or ProGuard rules.
  Notes: Warnings appear during `assembleRelease` but build succeeds. Verify they do not cause runtime issues.

- [ ] **TASK-007** — Add or strengthen tracker lifecycle tests.
  Files: `app/src/test/java/.../presentation/viewmodel/VibeTrackerViewModelTest.kt`.
  Notes: Monotonic clock is already injected; add tests for timezone/wall-clock jumps if missing.

- [ ] **TASK-008** — Verify Room migration coverage.
  Files: `app/src/androidTest/java/.../data/local/migration/MigrationTest.kt`.
  Notes: Schemas 1–11 exported; ensure all have migration tests.

- [ ] **TASK-009** — Run lint and fix critical issues.
  Files: project-wide.
  Notes: `./gradlew lint`.

## Phase C — UI/UX & Accessibility Polish

- [ ] **TASK-010** — Complete or simplify Journal screen.
  Files: `app/src/main/java/.../presentation/screens/JournalScreen.kt`, `JournalViewModel.kt`.
  Notes: Ensure every bottom-nav destination has useful behavior.

- [ ] **TASK-011** — Complete or simplify Vault screen.
  Files: `app/src/main/java/.../presentation/screens/VaultScreen.kt`, `VaultViewModel.kt`.
  Notes: Notes/prompts CRUD should work end-to-end.

- [ ] **TASK-012** — Add Compose navigation tests if missing.
  Files: `app/src/androidTest/java/.../presentation/ComposeContentTests.kt`.
  Notes: Verify all primary destinations reachable.

- [ ] **TASK-013** — Accessibility review.
  Files: All screens and components.
  Notes: Touch targets, content descriptions, contrast.

## Phase D — Release Pipeline & Physical Device QA

- [ ] **TASK-014** — Build signed release APK.
  Files: `app/build/outputs/apk/release/app-release.apk`.
  Notes: `./gradlew assembleRelease`.

- [ ] **TASK-015** — Verify install/upgrade/rollback.
  Files: release APK.
  Notes: Install fresh; upgrade from debug; verify data preserved.

- [ ] **TASK-016** — Create `auto_verify.sh` and `pixel_dev_loop.sh`.
  Files: `auto_verify.sh`, `pixel_dev_loop.sh`.
  Notes: Automate build, test, lint, install, launch, smoke test.

- [ ] **TASK-017** — Run physical-device/emulator smoke test.
  Files: `EVIDENCE_LOG.md`.
  Notes: Tracker, goals, navigation, haptics, backgrounding.

- [ ] **TASK-018** — Finalize release notes and complete release checklist.
  Files: `RELEASE_CHECKLIST.md`, `EVIDENCE_LOG.md`.
  Notes: Mark all items complete.

## Agent Session Guide

For each coding session:
1. Load relevant Superpowers skill.
2. Pick the next unchecked task from this roadmap.
3. Write failing tests first.
4. Implement minimal production code.
5. Run `./gradlew test` and `./gradlew assembleDebug`.
6. Update task checkbox to `[x]`.
7. Commit with conventional commit message.
8. Record evidence in `EVIDENCE_LOG.md`.
