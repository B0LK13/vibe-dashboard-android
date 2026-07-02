package com.vibecoding.android.domain.model

import java.time.Instant

/**
 * A build/sync/test event logged for an Android project.
 */
data class BuildEvent(
    val id: Long = 0L,
    val projectId: Long,
    val outcome: BuildOutcome,
    val type: BuildType = BuildType.BUILD,
    val durationMs: Long = 0L,
    val notes: String = "",
    val createdAt: Instant = Instant.now()
)

enum class BuildOutcome(
    val displayName: String
) {
    SUCCESS("Success"),
    FAILURE("Failure"),
    SKIPPED("Skipped")
}

enum class BuildType(
    val displayName: String
) {
    BUILD("Build"),
    SYNC("Gradle Sync"),
    TEST("Test"),
    INSTALL("Install"),
    BUNDLE("Bundle")
}
