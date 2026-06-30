package com.vibecoding.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalPeriod
import com.vibecoding.android.domain.model.GoalProgress
import com.vibecoding.android.domain.model.Streak
import com.vibecoding.android.domain.repository.GoalRepository
import com.vibecoding.android.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import javax.inject.Inject

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean
)

data class GoalsUiState(
    val isLoading: Boolean = true,
    val goals: List<GoalProgress> = emptyList(),
    val streak: Streak = Streak(
        currentStreakDays = 0,
        longestStreakDays = 0,
        lastSessionDate = null,
        totalSessions = 0,
        totalDurationMinutes = 0
    ),
    val achievements: List<Achievement> = emptyList()
)

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val goalRepository: GoalRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalsUiState())
    val uiState: StateFlow<GoalsUiState> = _uiState.asStateFlow()

    init {
        combine(
            goalRepository.getActiveGoalsStream(),
            sessionRepository.getAllSessionsStream()
        ) { goals, sessions ->
            refreshState(goals, sessions.size)
        }
            .onEach { state -> _uiState.value = state }
            .launchIn(viewModelScope)
    }

    fun createGoal(
        period: GoalPeriod,
        targetDurationMinutes: Long,
        vibeType: com.vibecoding.android.domain.model.VibeType? = null
    ) {
        viewModelScope.launch {
            val goal = Goal(
                period = period,
                targetDuration = Duration.ofMinutes(targetDurationMinutes),
                vibeType = vibeType
            )
            goalRepository.createGoal(goal)
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            goalRepository.deleteGoal(goal)
        }
    }

    private suspend fun refreshState(
        goals: List<Goal>,
        totalSessions: Int
    ): GoalsUiState {
        val today = LocalDate.now()
        val progresses = goals.map { goal ->
            goalRepository.calculateProgress(goal, today)
        }
        val streak = goalRepository.calculateStreak()
        val achievements = computeAchievements(streak, progresses)

        return GoalsUiState(
            isLoading = false,
            goals = progresses,
            streak = streak,
            achievements = achievements
        )
    }

    private fun computeAchievements(
        streak: Streak,
        progresses: List<GoalProgress>
    ): List<Achievement> {
        return listOf(
            Achievement(
                id = "first_session",
                title = "First Vibe",
                description = "Complete your first vibe coding session.",
                isUnlocked = streak.totalSessions >= 1
            ),
            Achievement(
                id = "ten_sessions",
                title = "Ten Deep Dives",
                description = "Complete 10 sessions.",
                isUnlocked = streak.totalSessions >= 10
            ),
            Achievement(
                id = "three_day_streak",
                title = "On Fire",
                description = "Maintain a 3-day streak.",
                isUnlocked = streak.currentStreakDays >= 3
            ),
            Achievement(
                id = "seven_day_streak",
                title = "Week Warrior",
                description = "Maintain a 7-day streak.",
                isUnlocked = streak.currentStreakDays >= 7
            ),
            Achievement(
                id = "goal_crusher",
                title = "Goal Crusher",
                description = "Complete all goals for today.",
                isUnlocked = progresses.isNotEmpty() && progresses.all { it.isCompleted }
            ),
            Achievement(
                id = "centurion",
                title = "Centurion",
                description = "Log 100 hours of vibe coding.",
                isUnlocked = streak.totalDurationMinutes >= 6000
            )
        )
    }
}
