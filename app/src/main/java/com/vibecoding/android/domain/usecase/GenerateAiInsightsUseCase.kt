package com.vibecoding.android.domain.usecase

import com.vibecoding.android.data.ai.router.RequestType
import com.vibecoding.android.data.ai.router.RouterRequest
import com.vibecoding.android.data.ai.router.Tier
import com.vibecoding.android.data.ai.router.VibeAiRouter
import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.InsightType
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.repository.BlockerRepository
import com.vibecoding.android.domain.repository.GoalRepository
import kotlinx.coroutines.flow.first
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Generates actionable insights using the local AI router.
 *
 * Falls back to the deterministic heuristic [GenerateInsightsUseCase] whenever
 * the router fails or returns unparseable output, guaranteeing offline-first,
 * zero-telemetry insights.
 */
class GenerateAiInsightsUseCase @Inject constructor(
    private val vibeAiRouter: VibeAiRouter,
    private val fallback: GenerateInsightsUseCase,
    private val blockerRepository: BlockerRepository,
    private val goalRepository: GoalRepository
) {

    suspend operator fun invoke(
        sessions: List<Session>,
        preferredTier: Tier? = null
    ): List<Insight> {
        if (sessions.isEmpty()) return emptyList()

        val endedSessions = sessions.filter { it.endedAt != null }
        val blockers = runCatching { blockerRepository.getRecentBlockers(10) }.getOrDefault(emptyList())
        val goals = runCatching { goalRepository.getActiveGoalsStream().first() }.getOrDefault(emptyList())

        val prompt = buildPrompt(endedSessions, blockers, goals)
        val request = RouterRequest(
            type = RequestType.INSIGHT,
            payload = prompt,
            userPreferredTier = preferredTier
        )

        return vibeAiRouter.route(request).getOrNull()?.let { response ->
            parseInsights(response.resultText).takeIf { it.isNotEmpty() }
                ?: fallback.generate(sessions)
        } ?: fallback.generate(sessions)
    }

    private fun parseInsights(text: String): List<Insight> {
        val insights = mutableListOf<Insight>()
        var currentTitle = ""
        var currentDescription = ""
        var currentType = InsightType.PRODUCTIVITY

        fun flush() {
            if (currentTitle.isNotBlank() && currentDescription.isNotBlank()) {
                insights.add(
                    Insight(
                        title = currentTitle,
                        description = currentDescription,
                        type = currentType
                    )
                )
            }
            currentTitle = ""
            currentDescription = ""
            currentType = InsightType.PRODUCTIVITY
        }

        text.lines().forEach { raw ->
            val line = raw.trim()
            when {
                line.startsWith("TITLE:", ignoreCase = true) -> {
                    currentTitle = line.substringAfter("TITLE:").trim()
                }
                line.startsWith("DESCRIPTION:", ignoreCase = true) -> {
                    currentDescription = line.substringAfter("DESCRIPTION:").trim()
                }
                line.startsWith("TYPE:", ignoreCase = true) -> {
                    currentType = parseType(line.substringAfter("TYPE:").trim())
                }
                line.isBlank() -> flush()
            }
        }
        flush()

        return insights.take(3)
    }

    private fun parseType(value: String): InsightType {
        return when (value.uppercase()) {
            "PRODUCTIVITY" -> InsightType.PRODUCTIVITY
            "MOOD" -> InsightType.MOOD
            "STREAK" -> InsightType.STREAK
            "VIBE" -> InsightType.VIBE
            "GOAL" -> InsightType.GOAL
            else -> InsightType.PRODUCTIVITY
        }
    }

    private fun buildPrompt(
        sessions: List<Session>,
        blockers: List<Blocker>,
        goals: List<Goal>
    ): String {
        val totalMinutes = sessions.sumOf { it.duration.toMinutes() }
        val avgScore = sessions.mapNotNull { it.productivityScore?.score }
            .takeIf { it.isNotEmpty() }
            ?.average()
            ?.toInt()
        val topVibe = sessions.groupingBy { it.vibeType }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
        val totalBlockers = blockers.size
        val lostMinutes = blockers.sumOf { it.timeLostMinutes }

        return buildString {
            appendLine("Generate up to 3 concise, actionable insights for an Android vibe coder based on their recent sessions.")
            appendLine("Use exactly this format for each insight:")
            appendLine()
            appendLine("TITLE: <short title>")
            appendLine("DESCRIPTION: <one sentence explanation>")
            appendLine("TYPE: <PRODUCTIVITY|MOOD|STREAK|VIBE|GOAL>")
            appendLine()
            appendLine("Context:")
            appendLine("- Sessions: ${sessions.size}")
            appendLine("- Total focus time: $totalMinutes minutes")
            avgScore?.let { appendLine("- Average productivity score: $it/100") }
            topVibe?.let { appendLine("- Most common vibe: ${it.displayName}") }
            if (totalBlockers > 0) {
                appendLine("- Blockers: $totalBlockers (${lostMinutes}m lost)")
            }
            if (goals.isNotEmpty()) {
                appendLine("- Active goals: ${goals.size}")
            }
            appendLine()
            appendLine("Make insights specific, honest, and useful. No markdown, no bullets inside fields.")
        }
    }
}
