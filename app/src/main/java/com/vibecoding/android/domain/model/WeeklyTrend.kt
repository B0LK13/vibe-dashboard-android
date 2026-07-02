package com.vibecoding.android.domain.model

import java.time.LocalDate

/**
 * Aggregated productivity metrics for a single ISO week (starting Monday).
 */
data class WeeklyTrend(
    val weekStart: LocalDate,
    val totalSessions: Int,
    val totalDurationMinutes: Int,
    val averageScore: Int,
    val bestDay: String?
)
