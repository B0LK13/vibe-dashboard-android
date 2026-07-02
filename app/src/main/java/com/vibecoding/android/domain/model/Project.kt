package com.vibecoding.android.domain.model

import java.time.Instant

/**
 * An Android project the user is building with vibe coding.
 */
data class Project(
    val id: Long = 0L,
    val name: String,
    val description: String = "",
    val packageName: String = "",
    val status: ProjectStatus = ProjectStatus.ACTIVE,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    val isActive: Boolean
        get() = status == ProjectStatus.ACTIVE
}

enum class ProjectStatus {
    ACTIVE,
    ARCHIVED
}
