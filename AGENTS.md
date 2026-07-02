# AGENTS.md — Vibe Dashboard Android

This file is a single source of truth for AI coding agents working on **Vibe Dashboard Android**. Read this before making changes. It is derived from the actual project contents, not assumptions.

## Project Overview

Vibe Dashboard Android is a privacy-first, offline Android companion for developers who use AI coding assistants. It tracks flow-state coding sessions, surfaces productivity insights, manages goals and streaks, and keeps a personal knowledge vault — all on the user's device.

- **App module package:** `com.vibecoding.android`
- **Wear module package:** `com.vibecoding.android.wear`
- **Application class:** `com.vibecoding.android.VibeCodingApplication`
- **Main entry activity:** `com.vibecoding.android.MainActivity`
- **Minimum SDK:** 26 (app), 30 (wear)
- **Compile / target SDK:** 35 (app compile), 34 (wear target)
- **Current version:** `1.0.0` (versionCode 1)

## Technology Stack

- **Language:** Kotlin 2.2.0
- **UI framework:** Jetpack Compose with Material 3 (Compose BOM 2024.09.02)
- **Architecture:** Clean Architecture / MVVM — UI → ViewModel → UseCase → Repository → Room
- **Dependency injection:** Hilt 2.56.1 + KSP 2.2.0-2.0.2
- **Local persistence:** Room 2.8.4 (SQLite) with schema export
- **Preferences:** DataStore 1.1.1
- **Reactive streams:** Kotlin Coroutines + Flow
- **Charts:** Vico 2.0.0-alpha.28
- **On-device AI:** ML Kit GenAI Prompt API 1.0.0-beta2
- **Background work:** WorkManager 2.9.1 with HiltWorkerFactory
- **Widget:** Glance 1.1.0
- **Build tool:** Gradle 8.11.1 with Android Gradle Plugin 8.9.0
- **JVM target:** Java 17

## Project Structure

```text
vibe-dashboard-android/
├── app/                                # Main Android application
│   ├── build.gradle.kts                # App dependencies and build config
│   ├── proguard-rules.pro              # R8/ProGuard keep rules
│   ├── schemas/                        # Exported Room schemas (versions 1–11)
│   ├── signing/                        # Release keystore (not tracked)
│   └── src/
│       ├── main/java/com/vibecoding/android/
│       │   ├── VibeCodingApplication.kt
│       │   ├── MainActivity.kt
│       │   ├── di/                     # Hilt modules
│       │   ├── data/
│       │   │   ├── ai/router/          # On-device AI router + cloud stubs
│       │   │   ├── export/             # Local file export writer
│       │   │   ├── local/              # Room database, DAOs, entities, converters, migrations
│       │   │   ├── mapper/             # Entity ↔ domain mappers
│       │   │   ├── repository/         # Repository implementations
│       │   │   ├── sync/               # Offline sync scheduler + stubs (disabled for MVP)
│       │   │   └── util/               # SystemMonotonicClock
│       │   ├── domain/
│       │   │   ├── model/              # Domain models (Session, Goal, Project, etc.)
│       │   │   ├── repository/         # Repository interfaces
│       │   │   ├── usecase/            # Use cases (tracker, insights, export, etc.)
│       │   │   └── util/               # MonotonicClock abstraction
│       │   └── presentation/
│       │       ├── components/         # Reusable Compose UI components
│       │       ├── navigation/         # VibeNavHost + Screen routes
│       │       ├── screens/            # Top-level screens
│       │       ├── theme/              # Colors, typography, shapes, theme
│       │       ├── util/               # Haptics helper
│       │       ├── viewmodel/          # Hilt ViewModels
│       │       └── widget/             # Glance home-screen widget
│       ├── test/java/                  # JVM unit tests
│       └── androidTest/java/           # Instrumentation / migration tests
├── wear/                               # WearOS companion module (MVP out-of-scope)
│   ├── build.gradle.kts
│   └── src/main/java/com/vibecoding/android/wear/
├── build.gradle.kts                    # Root plugin versions
├── settings.gradle.kts                 # Module inclusion + repositories
├── gradle.properties                   # Gradle JVM args + Android flags
├── gradle/wrapper/                     # Gradle wrapper
├── auto_verify.sh                      # Automated test/lint/build/signature pipeline
├── pixel_dev_loop.sh                   # ADB device/emulator smoke test loop
├── shizuku_loop.sh                     # On-device Shizuku smoke test loop
├── shizuku_ui_test.py                  # Python Shizuku UI automation
├── docs/                               # Product docs (PRD, vision, roadmap, etc.)
├── README.md
├── PRODUCT_SPECIFICATION.md
├── DEVELOPMENT_PLAN.md
├── TEST_STRATEGY.md
├── RELEASE_CHECKLIST.md
├── RELEASE_NOTES.md
├── MVP_GAP_ANALYSIS.md
├── ROADMAP.md
└── EVIDENCE_LOG.md
```

## Modules

### `:app`
The production Android application. It contains all MVP features and the bulk of the code.

### `:wear`
A WearOS companion module. It builds and passes tests, but it is explicitly **out of scope for the 1.0.0 MVP release** per `PRODUCT_SPECIFICATION.md` and `RELEASE_NOTES.md`.

## Build Commands

All commands run from the repository root.

```bash
# Quick debug build
./gradlew :app:assembleDebug

# Run unit tests (JVM)
./gradlew :app:test

# Run lint
./gradlew :app:lint

# Build release APK (requires release signing config in local.properties)
./gradlew :app:assembleRelease

# Build wear module
./gradlew :wear:assembleDebug :wear:assembleRelease

# Full automated verification pipeline (tests, lint, debug + release build, APK signature check)
./auto_verify.sh
```

The full pipeline also runs in CI via `.github/workflows/ci.yml` on pushes and pull requests to `main`.

### Signing

Release signing is configured in `app/build.gradle.kts` and reads from `local.properties`:

- `RELEASE_STORE_FILE`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

`local.properties` is git-ignored. The repository currently contains a `local.properties` with development credentials pointing to `app/signing/release.keystore`. Do not commit production keystores or credentials.

### Build Configuration Notes

- `android.aapt2FromMavenOverride=/root/Android/Sdk/build-tools/35.0.0/aapt2` is set in `gradle.properties` because the environment uses a local SDK path.
- Release builds enable R8 shrinking and resource shrinking via `isMinifyEnabled = true` and `isShrinkResources = true`.
- R8 emits non-blocking Kotlin metadata parsing warnings because Kotlin 2.2.0 metadata is newer than R8 8.9 expects. These are documented in `RELEASE_NOTES.md` and do not affect runtime behavior.

## Architecture Conventions

### Layer Responsibilities

- **Presentation layer** (`presentation.*`): Compose screens, components, ViewModels, navigation, theme, and widget. ViewModels expose `StateFlow` of UI state and delegate business logic to use cases.
- **Domain layer** (`domain.*`): Plain Kotlin models, repository interfaces, and use cases. No Android framework dependencies except for `java.time` and small utilities.
- **Data layer** (`data.*`): Room entities/DAOs, repository implementations, mappers, preferences, export, sync stubs, and the on-device AI router.

### Dependency Direction

Presentation → Domain ← Data. The domain layer defines interfaces; the data layer implements them. Hilt binds implementations to interfaces in `di.RepositoryModule`.

### Dependency Injection

- Application class is annotated with `@HiltAndroidApp`.
- Activities and ViewModels use `@AndroidEntryPoint` and `@HiltViewModel`.
- Database providers live in `di.DatabaseModule`.
- Repository bindings live in `di.RepositoryModule`.
- AI and cloud-sync bindings live in `di.AiModule` and `di.CloudSyncModule`.
- WorkManager is configured with `HiltWorkerFactory` in `VibeCodingApplication`.

### Navigation

Routes are defined in `presentation.navigation.Screen`:

- `tracker` — Vibe Tracker
- `journal` — AI Prompt Journal
- `vault` — Knowledge Vault
- `dashboard` — Stats / Dashboard
- `goals` — Goals & Streaks
- `objectives` — Projects & Objectives

`MainActivity` hosts a `Scaffold` with `VibeBottomBar` and `VibeNavHost`.

## Code Style Guidelines

- **Kotlin official code style** is enforced via `kotlin.code.style=official` in `gradle.properties`.
- **Naming:**
  - Compose screens/functions use PascalCase (`TrackerScreen`, `GlassCard`).
  - ViewModels end with `ViewModel`.
  - Use cases are verbs/nouns ending with `UseCase` (`TrackSessionUseCase`, `GenerateInsightsUseCase`).
  - Repository interfaces live in `domain.repository`; implementations live in `data.repository` and end with `Impl`.
  - Room entities end with `Entity`; DAOs end with `Dao`.
- **State management:** ViewModels use `MutableStateFlow` internally and expose read-only `StateFlow` via `asStateFlow()`. UI state classes are `sealed class` or `data class` inside or next to the ViewModel.
- **Coroutines:** Suspending functions for repository/use case calls. `viewModelScope.launch { ... }` for UI-triggered work. `Dispatchers.Default` for timer loops.
- **Theme:** Use `VibeCodingTheme` and `VibeTheme.extendedColors` for glassmorphism/neon accent colors. The default theme is dark (OLED true black). Dynamic color is disabled by default.
- **Haptics:** Use `Haptics` utility for tactile feedback on navigation, tracker controls, vibe selection, and goal actions.

## Testing Instructions

### Test Philosophy

The project follows Test-Driven Development: every production change should be accompanied by a failing test proving the gap and a passing test proving the fix. See `TEST_STRATEGY.md` for the full policy.

### Test Levels

1. **Unit tests** — `app/src/test/java/...`
   - Pure functions, use cases, repository logic, ViewModels with deterministic clocks.
   - Mocking via MockK (`io.mockk:mockk`).
   - Coroutines tested with `kotlinx-coroutines-test` and `runTest`.

2. **Migration tests** — `app/src/androidTest/java/.../data/local/migration/MigrationTest.kt`
   - Verify every exported Room schema migration from version 1 through 11.
   - No destructive fallback is allowed in release builds.

3. **Compose UI tests** — `app/src/androidTest/java/.../presentation/ComposeContentTests.kt`
   - Test that screen content composables render expected text/state for all primary destinations.

4. **Device QA scripts**
   - `pixel_dev_loop.sh` — ADB-based smoke test (build, install, launch, monkey-style checks).
   - `shizuku_loop.sh` — On-device install/launch/monkey/reinstall via Shizuku `rish`.
   - `shizuku_ui_test.py` — Python UI automation for bottom nav, tracker flow, goal creation, and backgrounding.

### Coverage Targets

- ViewModels: 80%+ line coverage.
- Use cases: 80%+ line coverage.
- Repositories: tested with in-memory Room or fakes.
- UI flows: at least one test per primary screen.

### Running Tests

```bash
# JVM unit tests
./gradlew :app:test

# Instrumentation tests (requires device/emulator)
./gradlew :app:connectedAndroidTest

# Migration tests specifically
./gradlew :app:connectedCheck

# Lint
./gradlew :app:lint

# Wear unit tests
./gradlew :wear:test
```

## Data Layer

### Database

- `VibeDatabase` is a Room database at version **11**.
- Entities: `SessionEntity`, `AiPromptEntity`, `GoalEntity`, `InsightEntity`, `NoteEntity`, `ProjectEntity`, `BlockerEntity`, `BuildEventEntity`, `ObjectiveEntity`, `PendingMutationEntity`, `RouterAnalyticsEntity`.
- Schema exports are written to `app/schemas/`.
- Migrations are named `MIGRATION_N_M` and are imported into both `VibeDatabase` and `MigrationTest`.

### Monotonic Timer

Session duration is protected from wall-clock jumps, process death, sleep, and timezone changes by storing monotonic timestamps (`startedAtMonotonicMs`, `lastResumeAtMonotonicMs`, `elapsedBeforePauseMs`). The system clock abstraction is `domain.util.MonotonicClock`, implemented by `data.util.SystemMonotonicClock` in production and by fakes in tests.

### Sync and Cloud

Cloud sync infrastructure exists (`data.sync.*`, `CloudSyncModule`, `PendingMutationEntity`, `SyncWorker`) but is **stubbed and disabled for MVP**. The release build does not make network calls for core features. The app does request `INTERNET` and `ACCESS_NETWORK_STATE` permissions because the AI router and cloud stubs are wired; in the MVP they are not activated.

## Privacy and Security

- **No telemetry or analytics by default.**
- **No network calls for core features.**
- All session, goal, insight, and vault data is stored in the app-private Room database.
- Export is user-initiated and writes to `context.filesDir/exports`, shared via `FileProvider` with authority `${applicationId}.fileprovider`.
- `android:allowBackup="true"` is enabled with custom backup rules in `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml`.
- The release keystore is excluded from Git via `.gitignore` (`*.jks`, `*.keystore`).
- Do not add opt-out telemetry, external crash reporting, or cloud sync activation without updating `PRODUCT_SPECIFICATION.md`, `RELEASE_NOTES.md`, and `MVP_GAP_ANALYSIS.md`.

## Release Process

1. Verify `./gradlew test` passes.
2. Verify `./gradlew lint` passes (documented non-blocking warnings are acceptable).
3. Build and sign release APK: `./gradlew assembleRelease`.
4. Run `auto_verify.sh` for the full pipeline.
5. Run physical-device or emulator QA: `pixel_dev_loop.sh` or `shizuku_loop.sh`.
6. Update `RELEASE_NOTES.md`, `RELEASE_CHECKLIST.md`, and `EVIDENCE_LOG.md`.
7. Ensure `MVP_GAP_ANALYSIS.md` and `ROADMAP.md` contain no open P0/P1 items that can be resolved without a device.

## Common Tasks for Agents

### Adding a New Screen

1. Add a route to `presentation.navigation.Screen`.
2. Wire it in `presentation.navigation.VibeNavHost`.
3. Add an entry to `presentation.components.VibeBottomBar` if it should be bottom-nav accessible.
4. Create the screen under `presentation.screens/`.
5. Add a Compose UI test in `ComposeContentTests.kt`.

### Adding a New Room Entity

1. Create the entity in `data.local.entity`.
2. Create the DAO in `data.local.dao`.
3. Add the entity and DAO to `VibeDatabase`.
4. Add a provider in `di.DatabaseModule`.
5. Bump the database version and add a migration `MIGRATION_N_M`.
6. Export the schema by building (`./gradlew :app:kspDebugKotlin`).
7. Add a migration test in `MigrationTest.kt`.
8. Update `EntityMapper` and create/update domain models and repository interfaces.

### Adding a New Use Case

1. Create the class in `domain.usecase` and inject dependencies via constructor.
2. Add unit tests in `app/src/test/java/.../domain/usecase/`.
3. Inject the use case into the relevant ViewModel.

### Modifying the Tracker

The tracker is the most timing-sensitive feature. Any change must:
- Preserve monotonic-clock behavior.
- Be covered by `TrackSessionUseCaseTest` or `VibeTrackerViewModelTest`.
- Handle process-death restoration via `VibeTrackerViewModel.restoreActiveSession()`.

## Notes and Caveats

- The project targets an Android SDK installed at `/root/Android/Sdk`. If you move the project, update `sdk.dir` in `local.properties` and the `aapt2FromMavenOverride` path in `gradle.properties`.
- The `wear` module is intentionally minimal and not shipped in 1.0.0.
- `data-integration-plan.md` describes a future autonomous telemetry platform. It is aspirational and **not implemented** in the MVP.
- Some release checklist items (explicit tracker/goal/haptics/widget verification) are pending device access and are tracked in `MVP_GAP_ANALYSIS.md` and `EVIDENCE_LOG.md`.

## Reference Documents

- `README.md` — Quick start, install, and feature list.
- `PRODUCT_SPECIFICATION.md` — MVP scope, user stories, and success criteria.
- `DEVELOPMENT_PLAN.md` — Architecture and implementation phases.
- `TEST_STRATEGY.md` — Testing philosophy, levels, and commands.
- `RELEASE_CHECKLIST.md` — Release gates and blockers.
- `RELEASE_NOTES.md` — Current release details and known limitations.
- `MVP_GAP_ANALYSIS.md` — P0/P1/P2 gaps and status.
- `ROADMAP.md` — Project phases and exit gates.
- `EVIDENCE_LOG.md` — Objective verification evidence.
