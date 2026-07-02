package com.vibecoding.android.domain.model

import java.time.Instant

/**
 * A normalized local telemetry event ingested from the host agent or device-local sources.
 */
data class TelemetryEvent(
    val id: String,
    val timestamp: Instant,
    val source: TelemetrySource,
    val type: String,
    val repoPath: String? = null,
    val projectId: Long? = null,
    val durationMs: Long? = null,
    val status: String? = null,
    val title: String? = null,
    val summary: String? = null,
    val payloadJson: String = "{}"
)
