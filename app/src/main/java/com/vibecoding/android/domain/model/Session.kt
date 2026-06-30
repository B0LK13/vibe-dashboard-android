package com.vibecoding.android.domain.model

import java.time.Instant
import java.time.Duration

/**
 * A Vibe Coding session tracked by the user.
 */
data class Session(
    val id: Long = 0L,
    val vibeType: VibeType,
    val startedAt: Instant,
    val endedAt: Instant? = null,
    val preSessionMood: Mood? = null,
    val postSessionMood: Mood? = null,
    val tags: List<String> = emptyList(),
    val notes: String = "",
    val taskCompletionCount: Int = 0,
    val productivityScore: ProductivityScore? = null
) {
    val duration: Duration
        get() = endedAt?.let { Duration.between(startedAt, it) } ?: Duration.between(startedAt, Instant.now())

    val isActive: Boolean
        get() = endedAt == null
}
