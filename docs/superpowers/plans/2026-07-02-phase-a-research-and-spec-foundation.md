# Phase A — Research & Spec Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Establish the canonical project documents (product spec, gap analysis, roadmap, test strategy, release checklist, evidence log) needed to drive the autonomous Android MVP loop.

**Architecture:** This phase is documentation and research only. It consumes existing project reports and code, applies `idea-generator`, `idea-validator`, and `product-planner`, and produces a single source of truth for subsequent implementation phases.

**Tech Stack:** Markdown documentation only. No code changes except a one-time Git initialization.

## Global Constraints

- Keep all documents in `/root/projects/vibe-dashboard-android/` root for visibility.
- Every claim in `EVIDENCE_LOG.md` must be reproducible with a concrete command or observation.
- No telemetry or network dependencies unless explicitly called out in `RELEASE_CHECKLIST.md`.
- MVP scope must fit the existing Kotlin/Compose/Room/Hilt stack.
- All P0 gaps must have acceptance criteria before Phase B begins.

---

### Task 1: Initialize Git and Evidence Log

**Files:**
- Create: `/root/projects/vibe-dashboard-android/.gitignore`
- Create: `/root/projects/vibe-dashboard-android/EVIDENCE_LOG.md`
- Run: `git init` in `/root/projects/vibe-dashboard-android/`

**Interfaces:**
- Produces: a Git repository with an initial `.gitignore` and an evidence log template.

- [ ] **Step 1: Check current Git state**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git status
```
Expected: `fatal: not a git repository (or any of the parent directories): .git`

- [ ] **Step 2: Write Android/Kotlin `.gitignore`**

Create `/root/projects/vibe-dashboard-android/.gitignore`:
```gitignore
# Gradle
.gradle/
build/
!gradle/wrapper/gradle-wrapper.jar
!**/src/main/**/build/
!**/src/test/**/build/

# Local configuration
local.properties
*.iml
.idea/
.DS_Store

# Android captures / outputs
/captures
.externalNativeBuild
.cxx
*.apk
*.ap_
*.aab

# Signing
*.jks
*.keystore

# OS
*.log
```

- [ ] **Step 3: Initialize repository and make initial commit**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git init -b main && git add . && git commit -m "chore: initialize repository with existing vibe dashboard codebase"
```
Expected: `main` branch created with all existing files committed.

- [ ] **Step 4: Create evidence log template**

Create `/root/projects/vibe-dashboard-android/EVIDENCE_LOG.md`:
```markdown
# Evidence Log — Vibe Dashboard Android

This file records objective verification evidence for the autonomous development loop.

## Format

| Date | Phase | Claim | Evidence | Status |
|------|-------|-------|----------|--------|
| YYYY-MM-DD | Phase X | Short claim | Command/output/observation | pass/fail |

## Phase A — Research & Spec Foundation

| Date | Claim | Evidence | Status |
|------|-------|----------|--------|

## Phase B — Core Hardening

| Date | Claim | Evidence | Status |
|------|-------|----------|--------|

## Phase C — UI/UX & Accessibility Polish

| Date | Claim | Evidence | Status |
|------|-------|----------|--------|

## Phase D — Release Pipeline & Physical Device QA

| Date | Claim | Evidence | Status |
|------|-------|----------|--------|
```

- [ ] **Step 5: Commit evidence log**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git add EVIDENCE_LOG.md .gitignore && git commit -m "docs: add evidence log and gitignore"
```

---

### Task 2: Generate Improvement Ideas

**Files:**
- Invoke skill: `idea-generator`
- Produces: `/root/projects/vibe-dashboard-android/docs/product-idea.md`

**Interfaces:**
- Consumes: `PROJECT_REPORT.md`, `IMPLEMENTATION_REPORT.md`, `README.md`.
- Produces: a list of candidate product improvements focused on the Android vibe-coding workflow.

- [ ] **Step 1: Read project reports**

Files already read in prior context; confirm they exist:
```bash
cd /root/projects/vibe-dashboard-android && ls -1 PROJECT_REPORT.md IMPLEMENTATION_REPORT.md README.md DEVELOPMENT_PLAN.md
```
Expected: all four files listed.

- [ ] **Step 2: Invoke idea-generator skill**

Use the native `Skill` tool:
```text
Skill: idea-generator
Args: (none)
```
Follow the skill instructions. Save the output concept to `/root/projects/vibe-dashboard-android/docs/product-idea.md`.

- [ ] **Step 3: Log idea generation in evidence log**

Append to `EVIDENCE_LOG.md`:
```markdown
| 2026-07-02 | Phase A | Generated candidate improvements | idea-generator output saved to docs/product-idea.md | pass |
```

---

### Task 3: Validate Improvement Ideas

**Files:**
- Invoke skill: `idea-validator`
- Read: `/root/projects/vibe-dashboard-android/docs/product-idea.md`
- Produces: validation notes (can be appended to `docs/product-idea.md` or saved separately).

**Interfaces:**
- Consumes: candidate ideas from Task 2.
- Produces: a filtered set of ideas worth implementing in the MVP.

- [ ] **Step 1: Invoke idea-validator skill**

Use the native `Skill` tool:
```text
Skill: idea-validator
Args: /root/projects/vibe-dashboard-android/docs/product-idea.md
```
Follow the skill instructions.

- [ ] **Step 2: Summarize validated ideas**

Write a short summary to `/root/projects/vibe-dashboard-android/docs/validated-ideas.md`:
```markdown
# Validated Ideas

## Ideas to keep for MVP

1. (from idea-validator output)
2. ...

## Ideas to defer or reject

1. ...

## Rationale

(1-2 paragraphs summarizing why these ideas improve the Android vibe-coding workflow)
```

- [ ] **Step 3: Commit**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git add docs/ && git commit -m "docs: generate and validate MVP improvement ideas"
```

---

### Task 4: Refresh Product Planning Documents

**Files:**
- Invoke skill: `product-planner`
- Produces: `/root/projects/vibe-dashboard-android/docs/product-vision.md`, `/root/projects/vibe-dashboard-android/docs/prd.md`, `/root/projects/vibe-dashboard-android/docs/product-roadmap.md`

**Interfaces:**
- Consumes: validated ideas and existing reports.
- Produces: refreshed product vision, PRD, and phased roadmap.

- [ ] **Step 1: Invoke product-planner skill**

Use the native `Skill` tool:
```text
Skill: product-planner
Args: (none)
```
Follow the skill instructions. The skill will create `docs/product-vision.md`, `docs/prd.md`, and `docs/product-roadmap.md`.

- [ ] **Step 2: Verify generated files exist**

Run:
```bash
cd /root/projects/vibe-dashboard-android && ls -1 docs/product-vision.md docs/prd.md docs/product-roadmap.md
```
Expected: all three files listed.

- [ ] **Step 3: Commit**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git add docs/ && git commit -m "docs: refresh product vision, PRD, and roadmap"
```

---

### Task 5: Write PRODUCT_SPECIFICATION.md

**Files:**
- Create: `/root/projects/vibe-dashboard-android/PRODUCT_SPECIFICATION.md`
- Read: `/root/projects/vibe-dashboard-android/docs/prd.md`

**Interfaces:**
- Consumes: PRD from Task 4.
- Produces: a single-page product specification for the autonomous loop.

- [ ] **Step 1: Extract MVP scope from PRD**

Read `/root/projects/vibe-dashboard-android/docs/prd.md` and identify:
- Target user
- Core value proposition
- MVP feature set
- Out-of-scope features
- Success metrics

- [ ] **Step 2: Write PRODUCT_SPECIFICATION.md**

Create `/root/projects/vibe-dashboard-android/PRODUCT_SPECIFICATION.md`:
```markdown
# Product Specification — Vibe Dashboard Android

## Target User

Android developers who want to track their AI-assisted, flow-state programming sessions.

## Core Value Proposition

A private, offline-first, visually polished dashboard that helps developers understand their coding flow, mood, productivity, and goals over time.

## MVP Feature Set

1. **Vibe Tracker**
   - Start/pause/resume/stop a session.
   - Select a vibe type (e.g., Deep Work, Learning, Debugging).
   - Tag pre/post-session mood.
   - Survive process death and clock changes.

2. **Journal / Session History**
   - List past sessions.
   - View session details (duration, vibe, mood, productivity).
   - (If scope permits) add session notes.

3. **Dashboard**
   - 90-day activity heatmap.
   - Vibe/mood distribution chart.
   - Productivity summary cards.
   - Generated insights.

4. **Goals & Streaks**
   - Create daily/weekly/custom goals.
   - Track progress and streaks.
   - Unlock achievements.

5. **Theming & UX**
   - Cyber-Zen OLED true-black theme.
   - Neon purple/blue/mint accents.
   - Glassmorphism cards.
   - Haptic feedback.

## Out of Scope for MVP

- Cloud sync or accounts.
- Social features or leaderboards.
- Advanced AI coaching beyond local insights.
- WearOS companion (exists as `wear/` module but not part of MVP release).

## Success Metrics

- `./gradlew assembleRelease` succeeds.
- `./gradlew test` passes.
- Physical-device smoke test passes.
- No P0/P1 gaps remain in `MVP_GAP_ANALYSIS.md`.
```

- [ ] **Step 3: Commit**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git add PRODUCT_SPECIFICATION.md && git commit -m "docs: add product specification"
```

---

### Task 6: Write MVP_GAP_ANALYSIS.md

**Files:**
- Create: `/root/projects/vibe-dashboard-android/MVP_GAP_ANALYSIS.md`
- Read: `/root/projects/vibe-dashboard-android/PROJECT_REPORT.md`, `/root/projects/vibe-dashboard-android/IMPLEMENTATION_REPORT.md`

**Interfaces:**
- Consumes: project reports and PRD.
- Produces: a prioritized gap list with acceptance criteria.

- [ ] **Step 1: Catalog gaps**

From existing reports, list gaps under P0/P1/P2/P3.

- [ ] **Step 2: Write MVP_GAP_ANALYSIS.md**

Create `/root/projects/vibe-dashboard-android/MVP_GAP_ANALYSIS.md`:
```markdown
# MVP Gap Analysis — Vibe Dashboard Android

## P0 — Must resolve before release

| ID | Gap | Acceptance Criteria | Phase |
|----|-----|---------------------|-------|
| GAP-001 | Journal screen incomplete or navigation placeholder | Journal has useful behavior OR is removed from primary navigation; every tab is tested | B/C |
| GAP-002 | Timer correctness across lifecycle not verified | Monotonic clock injected; tests cover pause/resume, sleep, process death, timezone, wall-clock jump | B |
| GAP-003 | Room migrations not tested | Migration tests exist for every exported schema; no destructive fallback in release | B |
| GAP-004 | No physical-device QA | Smoke test passes on Pixel/emulator for tracker, goals, navigation, haptics | D |
| GAP-005 | Release build not verified | Signed release APK builds, installs, upgrades, and preserves data | D |

## P1 — Should resolve before release

| ID | Gap | Acceptance Criteria | Phase |
|----|-----|---------------------|-------|
| GAP-006 | Limited ViewModel tests | All ViewModels have coroutine tests with fake repositories | C |
| GAP-007 | Limited Compose/navigation tests | Bottom navigation and primary screen flows have Compose tests | C |
| GAP-008 | No release signing/R8 policy | Release signing and ProGuard/R8 rules configured and tested | D |
| GAP-009 | No data export/backup policy | Backup/export behavior documented and verified | D |

## P2 — Nice to have

| ID | Gap | Acceptance Criteria | Phase |
|----|-----|---------------------|-------|
| GAP-010 | No CI pipeline | GitHub Actions or equivalent runs unit tests and builds on push | D |
| GAP-011 | Limited accessibility review | Accessibility lint passes; touch targets and semantics verified | C |

## P3 — Future

- Cloud sync.
- WearOS release.
- Advanced AI insights.
```

- [ ] **Step 3: Commit**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git add MVP_GAP_ANALYSIS.md && git commit -m "docs: add MVP gap analysis"
```

---

### Task 7: Write ROADMAP.md

**Files:**
- Create: `/root/projects/vibe-dashboard-android/ROADMAP.md`
- Read: `/root/projects/vibe-dashboard-android/MVP_GAP_ANALYSIS.md`, `/root/projects/vibe-dashboard-android/docs/product-roadmap.md`

**Interfaces:**
- Consumes: gap analysis and product roadmap.
- Produces: an execution roadmap with phase gates.

- [ ] **Step 1: Sequence tasks by phase**

Map each gap to a concrete task and phase.

- [ ] **Step 2: Write ROADMAP.md**

Create `/root/projects/vibe-dashboard-android/ROADMAP.md`:
```markdown
# Roadmap — Vibe Dashboard Android

## Phase A — Research & Spec Foundation (IN PROGRESS)

- [ ] Initialize Git and evidence log.
- [ ] Generate and validate improvement ideas.
- [ ] Refresh product vision, PRD, and roadmap.
- [ ] Write `PRODUCT_SPECIFICATION.md`.
- [ ] Write `MVP_GAP_ANALYSIS.md`.
- [ ] Write `ROADMAP.md`.
- [ ] Write `TEST_STRATEGY.md`.
- [ ] Write `RELEASE_CHECKLIST.md`.

**Exit gate:** All P0/P1 gaps documented with acceptance criteria.

## Phase B — Core Hardening

- [ ] Decide Journal scope (implement or remove).
- [ ] Inject monotonic clock into tracker.
- [ ] Add tracker lifecycle state-machine tests.
- [ ] Add Room migration tests for all schemas.
- [ ] Expand domain/use case test coverage.

**Exit gate:** `./gradlew test` passes; migration tests pass; timer invariants hold.

## Phase C — UI/UX & Accessibility Polish

- [ ] Implement or finalize Journal screen.
- [ ] Add ViewModel coroutine tests.
- [ ] Add Compose navigation/accessibility tests.
- [ ] Run design-system review.

**Exit gate:** All primary screens useful; tests and accessibility lint pass.

## Phase D — Release Pipeline & Physical Device QA

- [ ] Configure signed release build.
- [ ] Configure ProGuard/R8 rules.
- [ ] Define backup/export policy.
- [ ] Build and verify release APK.
- [ ] Run physical-device/emulator smoke tests.
- [ ] Finalize release notes and documentation.

**Exit gate:** Signed APK installs; data preserves on upgrade; release checklist complete.
```

- [ ] **Step 3: Commit**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git add ROADMAP.md && git commit -m "docs: add execution roadmap"
```

---

### Task 8: Write TEST_STRATEGY.md

**Files:**
- Create: `/root/projects/vibe-dashboard-android/TEST_STRATEGY.md`

**Interfaces:**
- Consumes: gap analysis and roadmap.
- Produces: a test strategy covering all test levels.

- [ ] **Step 1: Define test levels**

Identify unit, integration, migration, ViewModel, Compose, and instrumentation tests.

- [ ] **Step 2: Write TEST_STRATEGY.md**

Create `/root/projects/vibe-dashboard-android/TEST_STRATEGY.md`:
```markdown
# Test Strategy — Vibe Dashboard Android

## Philosophy

Test-Driven Development (RED/GREEN/REFACTOR) for every production change. Never mark work complete without a failing test proving the gap, then the passing test proving the fix.

## Test Levels

### Unit Tests

- **Location:** `app/src/test/java/...`
- **Scope:** Pure functions, use cases, repository logic with fakes.
- **Examples:**
  - `ValidateSessionsUseCase` detects orphaned active sessions.
  - `GenerateInsightsUseCase` aggregates session history correctly.
  - `RegenerateInsightsUseCase` persists insights.

### Migration Tests

- **Location:** `app/src/androidTest/java/.../migration/`
- **Scope:** Room migrations from every exported schema.
- **Requirement:** No destructive fallback in release builds.

### ViewModel Tests

- **Location:** `app/src/test/java/.../viewmodel/`
- **Scope:** State flow, timer behavior, UI events.
- **Tools:** `kotlinx-coroutines-test`, deterministic clock fake.

### Compose / Navigation Tests

- **Location:** `app/src/androidTest/java/.../ui/`
- **Scope:** Bottom navigation, screen flows, accessibility semantics.
- **Tools:** Compose UI test framework, Hilt testing.

### Instrumentation / Device QA

- **Location:** Manual/device smoke test checklist.
- **Scope:** Tracker lifecycle, backgrounding, haptics, goal creation, navigation.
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

- All unit tests pass.
- All migration tests pass.
- All Compose tests pass.
- Debug and release APKs build.
- Lint is clean.
```

- [ ] **Step 3: Commit**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git add TEST_STRATEGY.md && git commit -m "docs: add test strategy"
```

---

### Task 9: Write RELEASE_CHECKLIST.md

**Files:**
- Create: `/root/projects/vibe-dashboard-android/RELEASE_CHECKLIST.md`

**Interfaces:**
- Consumes: product spec and gap analysis.
- Produces: a release readiness checklist.

- [ ] **Step 1: Define release gates**

Cover signing, shrinking, install/upgrade, privacy, docs, and known limitations.

- [ ] **Step 2: Write RELEASE_CHECKLIST.md**

Create `/root/projects/vibe-dashboard-android/RELEASE_CHECKLIST.md`:
```markdown
# Release Checklist — Vibe Dashboard Android

## Build & Signing

- [ ] Release keystore configured (environment or project-local debug keystore for MVP).
- [ ] `signingConfigs.release` points to valid credentials.
- [ ] `assembleRelease` succeeds.

## Shrinking & Obfuscation

- [ ] ProGuard/R8 rules added for Hilt, Room, Compose, Vico.
- [ ] Release APK size is reasonable.
- [ ] Release build does not crash on launch.

## Install & Upgrade

- [ ] Fresh install of release APK succeeds.
- [ ] Upgrade from previous debug/release build preserves session/goal/insight data.
- [ ] Rollback behavior is documented.

## Privacy & Permissions

- [ ] No unexpected network permissions or telemetry.
- [ ] `android:allowBackup` and data export behavior documented.
- [ ] No third-party analytics or crash reporting without explicit opt-in.

## QA

- [ ] Physical-device/emulator smoke test passed.
- [ ] Tracker start/pause/resume/stop verified.
- [ ] Backgrounding and restoration verified.
- [ ] Goal creation and progress verified.
- [ ] Navigation across all tabs verified.
- [ ] Haptics verified.

## Documentation

- [ ] Release notes drafted.
- [ ] Known limitations documented.
- [ ] `README.md` updated with install instructions.

## Final Gate

- [ ] `MVP_GAP_ANALYSIS.md` has no open P0/P1 items.
- [ ] `ROADMAP.md` has no incomplete MVP tasks.
- [ ] `EVIDENCE_LOG.md` contains all verification evidence.
```

- [ ] **Step 3: Commit**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git add RELEASE_CHECKLIST.md && git commit -m "docs: add release checklist"
```

---

### Task 10: Finalize Phase A Evidence Log

**Files:**
- Modify: `/root/projects/vibe-dashboard-android/EVIDENCE_LOG.md`

**Interfaces:**
- Consumes: all prior tasks.
- Produces: updated evidence log showing Phase A completion.

- [ ] **Step 1: Record Phase A evidence**

Append to `EVIDENCE_LOG.md`:
```markdown
| 2026-07-02 | Phase A | Git repository initialized | `git status` shows clean working tree on main | pass |
| 2026-07-02 | Phase A | Improvement ideas generated | docs/product-idea.md created | pass |
| 2026-07-02 | Phase A | Ideas validated | docs/validated-ideas.md created | pass |
| 2026-07-02 | Phase A | Product planning refreshed | docs/product-vision.md, docs/prd.md, docs/product-roadmap.md created | pass |
| 2026-07-02 | Phase A | PRODUCT_SPECIFICATION.md written | File exists and covers MVP scope | pass |
| 2026-07-02 | Phase A | MVP_GAP_ANALYSIS.md written | P0/P1 gaps documented with acceptance criteria | pass |
| 2026-07-02 | Phase A | ROADMAP.md written | Phases and exit gates defined | pass |
| 2026-07-02 | Phase A | TEST_STRATEGY.md written | Test levels and commands defined | pass |
| 2026-07-02 | Phase A | RELEASE_CHECKLIST.md written | Release gates defined | pass |
```

- [ ] **Step 2: Final commit for Phase A**

Run:
```bash
cd /root/projects/vibe-dashboard-android && git add EVIDENCE_LOG.md && git commit -m "docs: finalize Phase A evidence log"
```

- [ ] **Step 3: Verify Phase A exit gate**

Run:
```bash
cd /root/projects/vibe-dashboard-android && ls -1 PRODUCT_SPECIFICATION.md MVP_GAP_ANALYSIS.md ROADMAP.md TEST_STRATEGY.md RELEASE_CHECKLIST.md EVIDENCE_LOG.md
```
Expected: all six files listed.

---

## Self-Review Checklist

- [ ] Spec coverage: every requirement in the design doc maps to a task.
- [ ] No placeholders: every task has exact file paths, commands, and expected outputs.
- [ ] Type consistency: document names match across tasks.

## Execution Handoff

After completing Phase A, use `superpowers:writing-plans` to create the Phase B implementation plan, then execute with `superpowers:subagent-driven-development` or `superpowers:executing-plans`.
