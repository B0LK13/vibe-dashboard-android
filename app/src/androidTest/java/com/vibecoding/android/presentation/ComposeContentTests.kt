package com.vibecoding.android.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.model.BuildOutcome
import com.vibecoding.android.domain.model.BuildType
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalPeriod
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.Note
import com.vibecoding.android.domain.model.NoteType
import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectivePriority
import com.vibecoding.android.domain.model.ObjectiveStatus
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.model.ProjectStatus
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.model.GoalProgress
import com.vibecoding.android.domain.model.Streak
import com.vibecoding.android.domain.usecase.BlockerAnalytics
import com.vibecoding.android.domain.usecase.BlockerCause
import com.vibecoding.android.domain.usecase.BuildHealthSummary
import com.vibecoding.android.domain.usecase.HealthTrend
import com.vibecoding.android.domain.usecase.ObjectiveSummary
import com.vibecoding.android.domain.usecase.ProjectHealth
import com.vibecoding.android.presentation.viewmodel.Achievement
import com.vibecoding.android.presentation.screens.DashboardScreenContent
import com.vibecoding.android.presentation.screens.GoalsScreenContent
import com.vibecoding.android.presentation.screens.JournalScreenContent
import com.vibecoding.android.presentation.screens.ObjectivesScreenContent
import com.vibecoding.android.presentation.screens.TelemetrySettingsScreenContent
import com.vibecoding.android.presentation.screens.TrackerScreenContent
import com.vibecoding.android.presentation.screens.VaultScreenContent
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.viewmodel.DashboardUiState
import com.vibecoding.android.presentation.viewmodel.GoalsUiState
import com.vibecoding.android.presentation.viewmodel.JournalUiState
import com.vibecoding.android.presentation.viewmodel.ObjectivesUiState
import com.vibecoding.android.presentation.viewmodel.ProductivitySummary
import com.vibecoding.android.presentation.viewmodel.TrackerProjectState
import com.vibecoding.android.presentation.viewmodel.TrackerUiState
import org.junit.Rule
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

class ComposeContentTests {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun trackerScreenContent_displaysIdleState() {
        composeTestRule.setContent {
            VibeCodingTheme {
                TrackerScreenContent(
                    uiState = TrackerUiState.Idle,
                    projectState = TrackerProjectState(),
                    onStart = { _, _ -> },
                    onTogglePause = {},
                    onStop = { _, _ -> },
                    onReset = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Vibe Tracker").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start Session").assertIsDisplayed()
        composeTestRule.onNodeWithText("Log Build Outcome").assertIsDisplayed()
    }

    @Test
    fun trackerScreenContent_displaysActiveSession() {
        val session = Session(
            id = 1L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = Instant.now(),
            projectId = 1L
        )

        composeTestRule.setContent {
            VibeCodingTheme {
                TrackerScreenContent(
                    uiState = TrackerUiState.Active(
                        session = session,
                        elapsed = Duration.ofMinutes(12),
                        isPaused = false
                    ),
                    projectState = TrackerProjectState(
                        projects = listOf(sampleProject()),
                        selectedProjectId = 1L,
                        isLoading = false
                    ),
                    onStart = { _, _ -> },
                    onTogglePause = {},
                    onStop = { _, _ -> },
                    onReset = {}
                )
            }
        }

        composeTestRule.onNodeWithText("00:12:00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Stop Session").assertIsDisplayed()
        composeTestRule.onNodeWithText("Log Blocker").assertIsDisplayed()
    }

    @Test
    fun dashboardScreenContent_displaysObjectiveSummary() {
        composeTestRule.setContent {
            VibeCodingTheme {
                DashboardScreenContent(
                    uiState = DashboardUiState(
                        isLoading = false,
                        objectiveSummary = ObjectiveSummary(
                            total = 5,
                            byStatus = mapOf(
                                ObjectiveStatus.DONE to 2,
                                ObjectiveStatus.IN_PROGRESS to 2,
                                ObjectiveStatus.BLOCKED to 1
                            ),
                            completionPercentage = 0.4f
                        )
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("Objectives").assertIsDisplayed()
        composeTestRule.onNodeWithText("40%").assertIsDisplayed()
        composeTestRule.onNodeWithText("2 done").assertIsDisplayed()
    }

    @Test
    fun journalScreenContent_displaysPromptsAndSearch() {
        composeTestRule.setContent {
            VibeCodingTheme {
                JournalScreenContent(
                    uiState = JournalUiState(
                        isLoading = false,
                        prompts = listOf(samplePrompt())
                    ),
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onNodeWithText("AI Prompt Journal").assertIsDisplayed()
        composeTestRule.onNodeWithText("Refactor prompt").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Search prompts").assertIsDisplayed()
    }

    @Test
    fun vaultScreenContent_displaysNotesAndFilters() {
        composeTestRule.setContent {
            VibeCodingTheme {
                VaultScreenContent(
                    uiState = com.vibecoding.android.presentation.viewmodel.VaultUiState(
                        isLoading = false,
                        notes = listOf(sampleNote())
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("Knowledge Vault").assertIsDisplayed()
        composeTestRule.onNodeWithText("Use Room").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("ADR")[0].assertIsDisplayed()
    }

    @Test
    fun goalsScreenContent_displaysStreakAndAchievements() {
        composeTestRule.setContent {
            VibeCodingTheme {
                GoalsScreenContent(
                    uiState = GoalsUiState(
                        isLoading = false,
                        streak = Streak(
                            currentStreakDays = 3,
                            longestStreakDays = 7,
                            lastSessionDate = LocalDate.now(),
                            totalSessions = 12,
                            totalDurationMinutes = 480
                        ),
                        achievements = listOf(
                            Achievement(
                                id = "first_flow",
                                title = "First Flow",
                                description = "Complete your first session",
                                isUnlocked = true
                            )
                        )
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("Goals").assertIsDisplayed()
        composeTestRule.onNodeWithText("3 day streak").assertIsDisplayed()
        composeTestRule.onNodeWithText("First Flow").assertIsDisplayed()
    }

    @Test
    fun objectivesScreenContent_displaysObjectivesAndStatusFilters() {
        composeTestRule.setContent {
            VibeCodingTheme {
                ObjectivesScreenContent(
                    uiState = ObjectivesUiState(
                        isLoading = false,
                        objectives = listOf(sampleObjective()),
                        projects = listOf(sampleProject())
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("Objectives").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ship MVP").assertIsDisplayed()
        composeTestRule.onNodeWithText("In Progress").assertIsDisplayed()
    }

    @Test
    fun telemetrySettingsScreenContent_displaysTitleAndDescription() {
        composeTestRule.setContent {
            VibeCodingTheme {
                TelemetrySettingsScreenContent()
            }
        }

        composeTestRule.onNodeWithText("Telemetry").assertIsDisplayed()
        composeTestRule.onNodeWithText("Live development telemetry is opt-in and local-only. Enable the host agent to feed Git, Gradle, ADB, and AI events.").assertIsDisplayed()
    }

    private fun sampleProject() = Project(
        id = 1L,
        name = "Vibe Dashboard",
        description = "Android companion",
        packageName = "com.vibecoding.android",
        status = ProjectStatus.ACTIVE,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )

    private fun samplePrompt() = AiPrompt(
        id = 1L,
        title = "Refactor prompt",
        promptText = "Refactor this code",
        strategy = PromptStrategy.REFACTORING,
        rating = 5
    )

    private fun sampleNote() = Note(
        id = 1L,
        title = "Use Room",
        content = "Room gives us type-safe SQL.",
        type = NoteType.ADR,
        tags = listOf("database")
    )

    private fun sampleObjective() = Objective(
        id = 1L,
        projectId = 1L,
        title = "Ship MVP",
        description = "Complete core features",
        status = ObjectiveStatus.IN_PROGRESS,
        priority = ObjectivePriority.HIGH
    )
}
