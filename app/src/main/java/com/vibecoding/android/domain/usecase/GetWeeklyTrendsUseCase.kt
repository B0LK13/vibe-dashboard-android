package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.WeeklyTrend
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import javax.inject.Inject

class GetWeeklyTrendsUseCase @Inject constructor() {

    operator fun invoke(sessions: List<Session>, weeks: Int = 4): List<WeeklyTrend> {
        if (sessions.isEmpty()) return emptyList()

        val endedSessions = sessions.filter { it.endedAt != null }
        if (endedSessions.isEmpty()) return emptyList()

        val trends = endedSessions
            .groupBy { it.startedAt.atZone(ZoneId.systemDefault()).toLocalDate().weekStartMonday() }
            .map { (weekStart, weekSessions) ->
                val totalDurationMinutes = weekSessions.sumOf {
                    it.duration.toMinutes().coerceAtLeast(0).toInt()
                }
                val scores = weekSessions.mapNotNull { it.productivityScore?.score }
                val averageScore = if (scores.isNotEmpty()) {
                    scores.average().toInt().coerceIn(0, 100)
                } else 0

                val bestDay = weekSessions
                    .groupBy { it.startedAt.atZone(ZoneId.systemDefault()).dayOfWeek }
                    .maxByOrNull { entry ->
                        entry.value.sumOf { it.duration.toMinutes().coerceAtLeast(0) }
                    }
                    ?.key
                    ?.getDisplayName(TextStyle.FULL, Locale.getDefault())

                WeeklyTrend(
                    weekStart = weekStart,
                    totalSessions = weekSessions.size,
                    totalDurationMinutes = totalDurationMinutes,
                    averageScore = averageScore,
                    bestDay = bestDay
                )
            }
            .sortedBy { it.weekStart }

        return if (weeks > 0) trends.takeLast(weeks) else trends
    }

    private fun LocalDate.weekStartMonday(): LocalDate {
        return with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
}
