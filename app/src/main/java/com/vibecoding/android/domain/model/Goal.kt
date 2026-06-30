package com.vibecoding.android.domain.model

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/**
 * A daily or weekly flow-state goal.
 */
data class Goal(
    val id: Long = 0L,
    val period: GoalPeriod,
    val targetDuration: Duration,
    val vibeType: VibeType? = null,
    val createdAt: Instant = Instant.now(),
    val isActive: Boolean = true
) {
    fun isForDate(date: LocalDate): Boolean = period.includes(date)
}

enum class GoalPeriod {
    DAILY,
    WEEKLY;

    fun includes(date: LocalDate): Boolean = when (this) {
        DAILY -> true
        WEEKLY -> true
    }
}

/**
 * Progress snapshot for a goal within a specific date range.
 */
data class GoalProgress(
    val goal: Goal,
    val currentDuration: Duration,
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val sessionsCompleted: Int
) {
    val percentage: Float
        get() = if (goal.targetDuration.isZero) 0f
        else (currentDuration.seconds.toFloat() / goal.targetDuration.seconds.toFloat()).coerceIn(0f, 1f)

    val isCompleted: Boolean
        get() = currentDuration >= goal.targetDuration
}

/**
 * Streak and achievement state.
 */
data class Streak(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val lastSessionDate: LocalDate?,
    val totalSessions: Int,
    val totalDurationMinutes: Long
)
