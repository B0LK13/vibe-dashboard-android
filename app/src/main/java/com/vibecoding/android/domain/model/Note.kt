package com.vibecoding.android.domain.model

import java.time.Instant

/**
 * A personal knowledge vault note: architecture decisions, debugging solutions,
 * code snippets, or anything the developer wants to remember.
 */
data class Note(
    val id: Long = 0L,
    val title: String,
    val content: String,
    val type: NoteType = NoteType.GENERAL,
    val tags: List<String> = emptyList(),
    val projectId: Long? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

enum class NoteType(
    val displayName: String
) {
    ADR("Architecture Decision"),
    DEBUG("Debugging Note"),
    SNIPPET("Code Snippet"),
    LEARNING("Learning"),
    GENERAL("General")
}
