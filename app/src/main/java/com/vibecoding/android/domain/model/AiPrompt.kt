package com.vibecoding.android.domain.model

import java.time.Instant

/**
 * A successful AI prompt logged during or after a vibe coding session.
 */
data class AiPrompt(
    val id: Long = 0L,
    val sessionId: Long? = null,
    val title: String,
    val promptText: String,
    val strategy: PromptStrategy,
    val outcome: String = "",
    val createdAt: Instant = Instant.now(),
    val isFavorite: Boolean = false,
    val tags: List<String> = emptyList(),
    val rating: Int = 0, // 0-5, 0 means unrated
    val usesCount: Int = 0
) {
    init {
        require(rating in 0..5) { "Rating must be between 0 and 5" }
        require(usesCount >= 0) { "Uses count cannot be negative" }
    }

    /**
     * A composite score that balances explicit rating, favorites, and reuse.
     * Returns 0.0 for unrated/unused prompts.
     */
    val score: Float
        get() = when {
            rating == 0 && usesCount == 0 && !isFavorite -> 0f
            else -> {
                val ratingComponent = if (rating > 0) rating / 5f else 0f
                val favoriteComponent = if (isFavorite) 0.2f else 0f
                val reuseComponent = (usesCount.coerceAtMost(10) / 10f) * 0.3f
                ((ratingComponent * 0.6f) + favoriteComponent + reuseComponent).coerceIn(0f, 1f)
            }
        }
}

enum class PromptStrategy(
    val displayName: String
) {
    FEW_SHOT("Few-shot"),
    CHAIN_OF_THOUGHT("Chain-of-thought"),
    SYSTEM_ROLE("System role"),
    REFACTORING("Refactoring"),
    EXPLAIN("Explain"),
    GENERATE("Generate"),
    DEBUG("Debug"),
    CUSTOM("Custom")
}
