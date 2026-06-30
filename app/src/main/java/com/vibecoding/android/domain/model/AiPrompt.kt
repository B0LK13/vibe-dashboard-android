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
    val tags: List<String> = emptyList()
)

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
