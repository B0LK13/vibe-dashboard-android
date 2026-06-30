package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.InsightType
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

class GenerateInsightsUseCase @Inject constructor() {

    fun generate(sessions: List<Session>): List<Insight> {
        if (sessions.isEmpty()) return emptyList()

        val insights = mutableListOf<Insight>()
        insights.addAll(analyzeBestDay(sessions))
        insights.addAll(analyzeBestVibe(sessions))
        insights.addAll(analyzeMoodCorrelation(sessions))
        insights.addAll(analyzeStreak(sessions))
        return insights
    }

    private fun analyzeBestDay(sessions: List<Session>): List<Insight> {
        if (sessions.size < 3) return emptyList()

        val avgByDay = sessions
            .filter { it.endedAt != null }
            .groupBy { it.startedAt.atZone(java.time.ZoneId.systemDefault()).dayOfWeek }
            .mapValues { entry ->
                entry.value.map { it.duration.toMinutes() }.average()
            }
            .filter { it.value > 0 }

        val bestDay = avgByDay.maxByOrNull { it.value } ?: return emptyList()
        val dayName = bestDay.key.getDisplayName(TextStyle.FULL, Locale.getDefault())

        return listOf(
            Insight(
                title = "Peak Coding Day",
                description = "You log the most vibe coding time on $dayName (avg ${bestDay.value.toInt()} min).",
                type = InsightType.PRODUCTIVITY
            )
        )
    }

    private fun analyzeBestVibe(sessions: List<Session>): List<Insight> {
        val byVibe = sessions.groupBy { it.vibeType }
        if (byVibe.size < 2) return emptyList()

        val bestVibe = byVibe.maxByOrNull { entry ->
            entry.value.map { it.productivityScore?.score ?: 0 }.average()
        } ?: return emptyList()

        val avgScore = bestVibe.value.map { it.productivityScore?.score ?: 0 }.average().toInt()

        return listOf(
            Insight(
                title = "Your Power Vibe",
                description = "${bestVibe.key.displayName} sessions score highest for you (avg ${avgScore}/100).",
                type = InsightType.VIBE,
                relatedVibe = bestVibe.key
            )
        )
    }

    private fun analyzeMoodCorrelation(sessions: List<Session>): List<Insight> {
        val withMood = sessions.mapNotNull { session ->
            session.postSessionMood?.let { mood ->
                session.productivityScore?.let { score -> mood to score.score }
            }
        }
        if (withMood.size < 3) return emptyList()

        val bestMood = withMood
            .groupBy { it.first }
            .mapValues { entry -> entry.value.map { it.second }.average() }
            .maxByOrNull { it.value }
            ?.key ?: return emptyList()

        return listOf(
            Insight(
                title = "Mood = Output",
                description = "Sessions ending in '${bestMood.displayName}' produce your best productivity scores.",
                type = InsightType.MOOD,
                relatedMood = bestMood
            )
        )
    }

    private fun analyzeStreak(sessions: List<Session>): List<Insight> {
        val dates = sessions
            .map { it.startedAt.atZone(java.time.ZoneId.systemDefault()).toLocalDate() }
            .toSortedSet()

        if (dates.isEmpty()) return emptyList()

        var longest = 0
        var current = 0
        var previous: java.time.LocalDate? = null

        dates.forEach { date ->
            if (previous != null && date == previous!!.plusDays(1)) {
                current++
            } else {
                current = 1
            }
            longest = maxOf(longest, current)
            previous = date
        }

        return listOf(
            Insight(
                title = if (longest >= 7) "Streak Master" else "Consistency",
                description = "Your longest vibe coding streak is $longest days. Keep the momentum going!",
                type = InsightType.STREAK
            )
        )
    }
}
