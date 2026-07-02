package com.vibecoding.android.domain.model

import java.time.Instant

/**
 * An Android feature or milestone tracked for a project.
 */
data class Objective(
    val id: Long = 0L,
    val projectId: Long,
    val title: String,
    val description: String = "",
    val status: ObjectiveStatus,
    val priority: ObjectivePriority,
    val targetDate: Instant? = null,
    val completedAt: Instant? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

enum class ObjectiveStatus(
    val displayName: String,
    val color: Int
) {
    NOT_STARTED("Not Started", 0xFF94A3B8.toInt()),
    IN_PROGRESS("In Progress", 0xFF00E5FF.toInt()),
    DONE("Done", 0xFF00FFB3.toInt()),
    BLOCKED("Blocked", 0xFFFF5252.toInt())
}

enum class ObjectivePriority(
    val displayName: String,
    val color: Int
) {
    LOW("Low", 0xFF94A3B8.toInt()),
    MEDIUM("Medium", 0xFFFFD600.toInt()),
    HIGH("High", 0xFFFFAB40.toInt()),
    CRITICAL("Critical", 0xFFFF5252.toInt())
}
