package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    tableName = "ai_prompts",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["sessionId"])]
)
data class AiPromptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: Long? = null,
    val title: String,
    val promptText: String,
    val strategyOrdinal: Int,
    val outcome: String = "",
    val createdAt: Instant = Instant.now(),
    val isFavorite: Boolean = false,
    val tags: String = "", // comma-separated
    val rating: Int = 0,
    val usesCount: Int = 0
)
