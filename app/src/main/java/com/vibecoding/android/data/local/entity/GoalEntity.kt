package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val periodOrdinal: Int,
    val targetDurationSeconds: Long,
    val vibeTypeOrdinal: Int? = null,
    val createdAt: Instant = Instant.now(),
    val isActive: Boolean = true
)
