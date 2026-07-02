package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.vibecoding.android.domain.model.BlockerCategory
import java.time.Instant

@Entity(
    tableName = "blockers",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionId"]),
        Index(value = ["categoryOrdinal"]),
        Index(value = ["createdAt"])
    ]
)
data class BlockerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: Long,
    val categoryOrdinal: Int = BlockerCategory.UNKNOWN.ordinal,
    val description: String = "",
    val timeLostMinutes: Int = 0,
    val createdAt: Instant = Instant.now()
)
