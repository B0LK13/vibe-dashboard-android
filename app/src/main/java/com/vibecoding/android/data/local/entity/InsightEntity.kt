package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "insights")
data class InsightEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String,
    val typeOrdinal: Int,
    val generatedAt: Instant = Instant.now(),
    val relatedVibeOrdinal: Int? = null,
    val relatedMoodOrdinal: Int? = null,
    val isRead: Boolean = false
)
