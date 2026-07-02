package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val vibeTypeOrdinal: Int,
    val startedAt: Instant,
    val endedAt: Instant? = null,
    val preSessionMoodOrdinal: Int? = null,
    val postSessionMoodOrdinal: Int? = null,
    val tags: String = "", // comma-separated
    val notes: String = "",
    val taskCompletionCount: Int = 0,
    val productivityScore: Int? = null,
    val focusWeight: Float? = null,
    val durationWeight: Float? = null,
    val completionWeight: Float? = null,
    val moodBonus: Float? = null,
    val projectId: Long? = null,
    val startedAtMonotonicMs: Long = 0L,
    val lastResumeAtMonotonicMs: Long = 0L,
    val elapsedBeforePauseMs: Long = 0L,
    val isPaused: Boolean = false
)
