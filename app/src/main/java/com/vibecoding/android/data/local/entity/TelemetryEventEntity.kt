package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for a normalized telemetry event persisted locally on the device.
 */
@Entity(tableName = "telemetry_events")
data class TelemetryEventEntity(
    @PrimaryKey
    val id: String,
    val timestampEpochMillis: Long,
    val source: String,
    val type: String,
    val repoPath: String?,
    val projectId: Long?,
    val durationMs: Long?,
    val status: String?,
    val title: String?,
    val summary: String?,
    val payloadJson: String,
    val processed: Boolean = false
)
