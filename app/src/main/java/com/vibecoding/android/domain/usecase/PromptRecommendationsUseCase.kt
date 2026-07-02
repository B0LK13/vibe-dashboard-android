package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.repository.AiPromptRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Recommendations for the prompt journal: top rated, most reused, and a curated blend.
 */
data class PromptRecommendations(
    val topRated: List<AiPrompt>,
    val mostUsed: List<AiPrompt>,
    val recommendedForYou: List<AiPrompt>,
    val topStrategy: PromptStrategy?
)

class PromptRecommendationsUseCase @Inject constructor(
    private val aiPromptRepository: AiPromptRepository
) {

    fun recommendations(limit: Int = 5): Flow<PromptRecommendations> = combine(
        aiPromptRepository.getTopRatedPromptsStream(limit),
        aiPromptRepository.getMostUsedPromptsStream(limit)
    ) { topRated, mostUsed ->
        val scored = (topRated + mostUsed)
            .distinctBy { it.id }
            .filter { it.score > 0f }
            .sortedByDescending { it.score }

        val recommended = buildRecommendedList(scored, limit)
        val topStrategy = recommended
            .groupingBy { it.strategy }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        PromptRecommendations(
            topRated = topRated,
            mostUsed = mostUsed,
            recommendedForYou = recommended,
            topStrategy = topStrategy
        )
    }

    /**
     * Build a diverse recommendation list that surfaces the highest composite-score prompts
     * while avoiding duplicates and promoting strategy variety.
     */
    private fun buildRecommendedList(scored: List<AiPrompt>, limit: Int): List<AiPrompt> {
        if (scored.isEmpty()) return emptyList()

        val result = mutableListOf<AiPrompt>()
        val seenStrategies = mutableSetOf<PromptStrategy>()

        // First pass: one prompt per strategy, highest score first.
        for (prompt in scored) {
            if (result.size >= limit) break
            if (prompt.strategy !in seenStrategies) {
                result.add(prompt)
                seenStrategies.add(prompt.strategy)
            }
        }

        // Second pass: fill remaining slots with the highest overall scores.
        for (prompt in scored) {
            if (result.size >= limit) break
            if (prompt !in result) {
                result.add(prompt)
            }
        }

        return result
    }
}
