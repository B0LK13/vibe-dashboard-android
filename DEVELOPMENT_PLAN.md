# Vibe Coding — Android Development Plan

A native Android application for AI-assisted, flow-state programming tracking.

## Stack

- Kotlin + Jetpack Compose (Material 3)
- Clean Architecture: UI → ViewModel → UseCase → Repository → Room
- Hilt for dependency injection
- Kotlin Coroutines + Flow for reactive data
- Room Database for local persistence
- Vico for charts and visualizations
- Jetpack Navigation Compose

## Project Structure

```
vibe-dashboard-android/
├── app/
│   ├── build.gradle.kts              # App-level dependencies
│   └── src/main/java/com/vibecoding/android/
│       ├── VibeCodingApplication.kt  # Hilt application entry
│       ├── MainActivity.kt           # Compose entry point
│       ├── di/
│       │   ├── DatabaseModule.kt     # Room + DAO providers
│       │   └── RepositoryModule.kt   # Repository bindings
│       ├── data/
│       │   ├── local/
│       │   │   ├── VibeDatabase.kt
│       │   │   ├── Converters.kt
│       │   │   ├── dao/
│       │   │   │   ├── SessionDao.kt
│       │   │   │   ├── AiPromptDao.kt
│       │   │   │   ├── GoalDao.kt
│       │   │   │   └── InsightDao.kt
│       │   │   ├── entity/
│       │   │   │   ├── SessionEntity.kt
│       │   │   │   ├── AiPromptEntity.kt
│       │   │   │   ├── GoalEntity.kt
│       │   │   │   └── InsightEntity.kt
│       │   │   └── migration/
│       │   │       └── Migrations.kt
│       │   ├── mapper/
│       │   │   └── EntityMapper.kt
│       │   └── repository/
│       │       ├── SessionRepositoryImpl.kt
│       │       ├── AiPromptRepositoryImpl.kt
│       │       ├── GoalRepositoryImpl.kt
│       │       └── InsightRepositoryImpl.kt
│       ├── domain/
│       │   ├── model/
│       │   │   ├── Session.kt
│       │   │   ├── VibeType.kt
│       │   │   ├── Mood.kt
│       │   │   ├── AiPrompt.kt
│       │   │   ├── ProductivityScore.kt
│       │   │   ├── Insight.kt
│       │   │   └── Goal.kt
│       │   ├── repository/
│       │   │   ├── SessionRepository.kt
│       │   │   ├── AiPromptRepository.kt
│       │   │   ├── GoalRepository.kt
│       │   │   └── InsightRepository.kt
│       │   └── usecase/
│       │       ├── TrackSessionUseCase.kt
│       │       ├── GenerateInsightsUseCase.kt
│       │       ├── RegenerateInsightsUseCase.kt
│       │       ├── SeedDataUseCase.kt
│       │       └── ValidateSessionsUseCase.kt
│       └── presentation/
│           ├── navigation/
│           │   └── VibeNavHost.kt
│           ├── components/
│           │   ├── GlassCard.kt
│           │   ├── VibeBottomBar.kt
│           │   ├── VibeChip.kt
│           │   ├── VibeSelector.kt
│           │   ├── MoodTagBottomSheet.kt
│           │   ├── ActivityHeatmap.kt
│           │   ├── VibeMoodChart.kt
│           │   ├── ProductivityCard.kt
│           │   ├── InsightCard.kt
│           │   ├── GoalProgressCard.kt
│           │   ├── StreakCard.kt
│           │   ├── FlameBadge.kt
│           │   ├── AchievementCard.kt
│           │   ├── AddGoalDialog.kt
│           │   └── NoRippleClickable.kt
│           ├── screens/
│           │   ├── TrackerScreen.kt
│           │   ├── JournalScreen.kt
│           │   ├── DashboardScreen.kt
│           │   └── GoalsScreen.kt
│           ├── theme/
│           │   ├── Color.kt
│           │   ├── Theme.kt
│           │   ├── Type.kt
│           │   ├── Shape.kt
│           │   └── ModelColors.kt
│           ├── util/
│           │   └── Haptics.kt
│           └── viewmodel/
│               ├── VibeTrackerViewModel.kt
│               ├── DashboardViewModel.kt
│               └── GoalsViewModel.kt
└── build.gradle.kts
```

## Phases

### Phase 1: Project Setup & Architecture ✅
- Gradle Kotlin DSL project scaffold.
- Hilt, Room, Navigation, Vico dependencies.
- Core domain models: `Session`, `VibeType`, `Mood`, `AiPrompt`, `ProductivityScore`, `Insight`, `Goal`, `Streak`.
- Room database, DAOs, entity mappers, repository interfaces + implementations.
- DI modules and base use cases (`TrackSessionUseCase`, `GenerateInsightsUseCase`).

### Phase 2: Core UI & Theming ✅
- Complete "Cyber-Zen" Material 3 theme (true black OLED, neon accents, glassmorphism).
- Bottom navigation bar with Tracker / Journal / Dashboard / Goals.
- Screen scaffolds and shared components (`GlassCard`, `GlowSurface`, `VibeChip`, `VibeBottomBar`).

### Phase 3: The Vibe Tracker ✅
- `VibeTrackerViewModel` with timer, pause/resume, stop, and active-session restoration.
- `TrackerScreen` with animated breathing ring, elapsed time display, and session controls.
- `VibeSelector` for choosing the vibe type before starting.
- `MoodTagBottomSheet` for pre/post-session mood tagging.
- Start / pause / stop flow wired to `TrackSessionUseCase` and `SessionRepository`.

### Phase 4: Data Layer Polish ✅
- Room schema export (`app/schemas/`) and versioned migration `1 → 2` for the new `insights` table.
- `InsightEntity`, `InsightDao`, `InsightRepository`, and `GenerateInsightsUseCase` wired to persist insights.
- `SeedDataUseCase` creates default daily/weekly goals and sample AI prompts on first launch.
- `ValidateSessionsUseCase` detects orphaned active sessions, negative durations, and future sessions with a `repair()` routine.
- `RegenerateInsightsUseCase` for one-shot insights generation.

### Phase 5: Advanced Statistics & Charts ✅
- `DashboardViewModel` aggregates heatmap, vibe/mood, and productivity data from sessions.
- `ActivityHeatmap` — GitHub-style 90-day contribution heatmap.
- `VibeMoodChart` — horizontal bar chart showing total minutes per vibe.
- `ProductivityCard` / `ProductivitySummaryRow` — sessions, total time, and average score cards.
- `InsightCard` and insights section on the dashboard.
- Dashboard screen wired to repositories and `RegenerateInsightsUseCase`.

### Phase 6: Goals, Streaks & Polish ✅
- `GoalsViewModel` computes goal progress, streak state, and achievement unlocks from live sessions/goals.
- `GoalsScreen` displays streak metrics, active goal cards, and a locked/unlocked achievement grid with add-goal bottom sheet.
- `Haptics` utility integrated into bottom navigation, tracker controls, vibe selector, goal creation, and goal deletion.
- Micro-interactions: `AnimatedContent` metric values, pulsing flame badge, animated list placement, and `LazyColumn` scroll optimization.

## Build & Test

```bash
# Sync and build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew test

# Run instrumentation tests
./gradlew connectedAndroidTest
```

## Validation Criteria

- `./gradlew assembleDebug` succeeds.
- `./gradlew test` passes.
- All screens navigate correctly via bottom bar.
- Goals & streaks UI reflects active goals, progress, and achievements.
