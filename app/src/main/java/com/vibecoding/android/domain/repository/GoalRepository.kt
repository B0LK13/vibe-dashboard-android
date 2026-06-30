package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalProgress
import com.vibecoding.android.domain.model.Streak
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface GoalRepository {
    suspend fun createGoal(goal: Goal): Long
    suspend fun updateGoal(goal: Goal)
    suspend fun deleteGoal(goal: Goal)
    suspend fun getGoalById(id: Long): Goal?
    fun getActiveGoalsStream(): Flow<List<Goal>>
    suspend fun calculateProgress(goal: Goal, date: LocalDate): GoalProgress
    suspend fun calculateStreak(): Streak
}
