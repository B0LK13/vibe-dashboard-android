package com.vibecoding.android.domain.usecase

import com.vibecoding.android.data.ai.router.RequestType
import com.vibecoding.android.data.ai.router.RouterRequest
import com.vibecoding.android.data.ai.router.Tier
import com.vibecoding.android.data.ai.router.VibeAiRouter
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.repository.SessionRepository
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/**
 * Generates a morning brief summarizing yesterday's vibe coding sessions.
 *
 * The brief is produced by [VibeAiRouter], which may use on-device Gemini Nano
 * or escalate to a cloud model depending on context.
 */
class GenerateMorningBriefUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val vibeAiRouter: VibeAiRouter
) {

    suspend operator fun invoke(preferredTier: Tier? = null): MorningBrief {
        val yesterday = LocalDate.now().minusDays(1)
        val start = yesterday.atStartOfDay(ZoneId.systemDefault()).toInstant()
        val end = yesterday.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()

        val sessions = sessionRepository.getSessionsInRange(start, end)
            .filter { it.endedAt != null }

        if (sessions.isEmpty()) {
            return MorningBrief(
                text = "No sessions logged yesterday. Start one when you're ready.",
                tierUsed = Tier.LOCAL
            )
        }

        val prompt = buildPrompt(sessions, yesterday)
        val response = vibeAiRouter.route(
            RouterRequest(
                type = RequestType.MORNING_BRIEF,
                payload = prompt,
                userPreferredTier = preferredTier
            )
        )

        return response.getOrNull()?.let {
            MorningBrief(text = it.resultText, tierUsed = it.tierUsed)
        } ?: MorningBrief(
            text = generateFallbackBrief(sessions, yesterday),
            tierUsed = Tier.LOCAL
        )
    }

    private fun generateFallbackBrief(sessions: List<Session>, date: LocalDate): String {
        val totalMinutes = sessions.sumOf { it.duration.toMinutes() }
        val vibeCounts = sessions.groupingBy { it.vibeType }.eachCount()
        val topVibe = vibeCounts.maxByOrNull { it.value }?.key?.displayName ?: "mixed"
        val avgScore = sessions.mapNotNull { it.productivityScore?.score }
            .takeIf { it.isNotEmpty() }
            ?.average()
            ?.toInt()

        val scoreText = if (avgScore != null) " with an average productivity score of $avgScore/100" else ""
        return "Yesterday ($date), you completed ${sessions.size} session(s) totaling $totalMinutes minutes of focus. Your primary vibe was $topVibe$scoreText. Keep up the great work today!"
    }

    private fun buildPrompt(sessions: List<Session>, date: LocalDate): String {
        val totalMinutes = sessions.sumOf { it.duration.toMinutes() }
        val vibeCounts = sessions.groupingBy { it.vibeType }.eachCount()
        val topVibe = vibeCounts.maxByOrNull { it.value }?.key
        val avgScore = sessions.mapNotNull { it.productivityScore?.score }
            .takeIf { it.isNotEmpty() }
            ?.average()
            ?.toInt()

        val lines = buildString {
            appendLine("Summarize yesterday's ($date) vibe coding sessions in 1-2 sentences.")
            appendLine("Sessions: ${sessions.size}")
            appendLine("Total focus time: ${totalMinutes} minutes")
            appendLine("Top vibe type: ${topVibe?.displayName ?: "mixed"}")
            if (avgScore != null) appendLine("Average productivity score: $avgScore/100")
            appendLine("Keep it concise, friendly, and actionable.")
        }
        return lines
    }

    data class MorningBrief(
        val text: String,
        val tierUsed: Tier
    )
}
