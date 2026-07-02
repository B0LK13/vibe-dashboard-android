package com.vibecoding.android.domain.model

import java.time.Instant

/**
 * A blocker or interruption captured during a vibe coding session.
 */
data class Blocker(
    val id: Long = 0L,
    val sessionId: Long,
    val category: BlockerCategory = BlockerCategory.UNKNOWN,
    val description: String = "",
    val timeLostMinutes: Int = 0,
    val createdAt: Instant = Instant.now()
)

enum class BlockerCategory(
    val displayName: String
) {
    BUILD_ERROR("Build Error"),
    DEPENDENCY_ISSUE("Dependency Issue"),
    EMULATOR_DEVICE("Emulator / Device"),
    AI_MISUNDERSTANDING("AI Misunderstanding"),
    LOGIC_BUG("Logic Bug"),
    PERFORMANCE("Performance"),
    UNKNOWN("Other")
}
