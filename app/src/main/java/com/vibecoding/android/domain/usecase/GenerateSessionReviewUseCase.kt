package com.vibecoding.android.domain.usecase

import com.vibecoding.android.data.ai.router.RequestType
import com.vibecoding.android.data.ai.router.RouterRequest
import com.vibecoding.android.data.ai.router.Tier
import com.vibecoding.android.data.ai.router.VibeAiRouter
import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.Note
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.SessionReview
import com.vibecoding.android.domain.repository.AiPromptRepository
import com.vibecoding.android.domain.repository.BlockerRepository
import com.vibecoding.android.domain.repository.GoalRepository
import com.vibecoding.android.domain.repository.NoteRepository
import kotlinx.coroutines.flow.first
import java.time.Duration
import javax.inject.Inject

private fun Goal.description(): String {
    val vibe = vibeType?.displayName ?: "Mixed"
    val periodName = period.name.lowercase().replaceFirstChar { it.uppercase() }
    return "$periodName $vibe goal"
}

/**
 * Generates an end-of-session review with an AI-generated summary and a
 * deterministic fallback for offline or failure scenarios.
 */
class GenerateSessionReviewUseCase @Inject constructor(
    private val blockerRepository: BlockerRepository,
    private val noteRepository: NoteRepository,
    private val promptRepository: AiPromptRepository,
    private val goalRepository: GoalRepository,
    private val vibeAiRouter: VibeAiRouter
) {

    suspend operator fun invoke(
        session: Session,
        preferredTier: Tier? = null
    ): SessionReview {
        val blockers = blockerRepository.getBlockersBySessionStream(session.id).first()
        val notes = noteRepository.getAllNotesStream().first().take(3)
        val prompts = promptRepository.getTopRatedPromptsStream(limit = 3).first()
        val goals = goalRepository.getActiveGoalsStream().first()

        val prompt = buildPrompt(session, blockers, notes, prompts, goals)
        val request = RouterRequest(
            type = RequestType.SESSION_REVIEW,
            payload = prompt,
            userPreferredTier = preferredTier
        )

        return vibeAiRouter.route(request).getOrNull()?.let { response ->
            parseReview(response.resultText, response.tierUsed)
        } ?: generateFallbackReview(session, blockers, prompts, goals)
    }

    private fun parseReview(text: String, tierUsed: Tier): SessionReview {
        val summary = extractSummary(text)
        val nextTask = extractNextTask(text)
        return SessionReview(
            summary = summary.ifBlank { text.trim() },
            nextTaskSuggestion = nextTask.ifBlank { "Keep the momentum going." },
            tierUsed = tierUsed
        )
    }

    private fun extractSummary(text: String): String {
        val marker = "SUMMARY:"
        val nextMarker = "NEXT_TASK:"
        return when {
            text.contains(marker, ignoreCase = true) -> {
                val start = text.indexOf(marker, ignoreCase = true) + marker.length
                val end = if (text.contains(nextMarker, ignoreCase = true)) {
                    text.indexOf(nextMarker, ignoreCase = true)
                } else text.length
                text.substring(start, end).trim()
            }
            else -> text.trim().lines().firstOrNull()?.trim() ?: text.trim()
        }
    }

    private fun extractNextTask(text: String): String {
        val marker = "NEXT_TASK:"
        return if (text.contains(marker, ignoreCase = true)) {
            text.substring(text.indexOf(marker, ignoreCase = true) + marker.length).trim()
        } else {
            ""
        }
    }

    private fun generateFallbackReview(
        session: Session,
        blockers: List<Blocker>,
        prompts: List<AiPrompt>,
        goals: List<Goal>
    ): SessionReview {
        val durationMinutes = session.duration.toMinutes().coerceAtLeast(1)
        val vibe = session.vibeType.displayName
        val moodText = session.postSessionMood?.displayName ?: session.preSessionMood?.displayName

        val summary = buildString {
            append("You completed a $vibe session of $durationMinutes minutes")
            if (session.taskCompletionCount > 0) {
                append(" and finished ${session.taskCompletionCount} task(s)")
            }
            append(".")
            moodText?.let { append(" End-of-session mood: $it.") }
        }

        val nextTask = when {
            blockers.isNotEmpty() -> {
                val top = blockers.maxByOrNull { it.timeLostMinutes }
                    ?: blockers.first()
                "Address your top blocker: ${top.category.displayName}" +
                    (top.description.takeIf { it.isNotBlank() }?.let { " — $it" } ?: "")
            }
            prompts.isNotEmpty() -> "Reuse your highest-rated prompt: \"${prompts.first().title}\""
            goals.isNotEmpty() -> "Work toward your active goal: ${goals.first().description()}"
            else -> "Start your next focused session when you're ready."
        }

        return SessionReview(summary = summary, nextTaskSuggestion = nextTask, tierUsed = Tier.LOCAL)
    }

    private fun buildPrompt(
        session: Session,
        blockers: List<Blocker>,
        notes: List<Note>,
        prompts: List<AiPrompt>,
        goals: List<Goal>
    ): String {
        val durationMinutes = session.duration.toMinutes().coerceAtLeast(1)
        return buildString {
            appendLine("Write a brief end-of-session review for an Android vibe coding session.")
            appendLine("Format your response exactly like this:")
            appendLine("SUMMARY: <one sentence celebrating what happened>")
            appendLine("NEXT_TASK: <one concrete, actionable next step>")
            appendLine()
            appendLine("Session details:")
            appendLine("- Vibe: ${session.vibeType.displayName}")
            appendLine("- Duration: $durationMinutes minutes")
            appendLine("- Tasks completed: ${session.taskCompletionCount}")
            session.postSessionMood?.let { appendLine("- End mood: ${it.displayName}") }
            session.preSessionMood?.let { appendLine("- Start mood: ${it.displayName}") }
            if (blockers.isNotEmpty()) {
                appendLine("- Blockers: ${blockers.size} (${blockers.sumOf { it.timeLostMinutes }} min lost)")
            }
            if (notes.isNotEmpty()) {
                appendLine("- Recent notes: ${notes.joinToString { it.title }}")
            }
            if (prompts.isNotEmpty()) {
                appendLine("- Top prompts: ${prompts.joinToString { it.title }}")
            }
            if (goals.isNotEmpty()) {
                appendLine("- Active goals: ${goals.joinToString { it.description() }}")
            }
            appendLine()
            appendLine("Keep it concise, friendly, and specific.")
        }
    }
}
