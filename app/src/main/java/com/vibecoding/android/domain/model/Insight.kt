package com.vibecoding.android.domain.model

import java.time.Instant

/**
 * Auto-generated insight derived from session statistics.
 */
data class Insight(
    val id: Long = 0L,
    val title: String,
    val description: String,
    val type: InsightType,
    val generatedAt: Instant = Instant.now(),
    val relatedVibe: VibeType? = null,
    val relatedMood: Mood? = null,
    val isRead: Boolean = false
)

enum class InsightType {
    PRODUCTIVITY,
    MOOD,
    STREAK,
    VIBE,
    GOAL
}
