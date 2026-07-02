package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "telemetry_events",
    indices = [
        Index(value = ["timestampEpochMillis"]),
        Index(value = ["source"])
    ]
)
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
