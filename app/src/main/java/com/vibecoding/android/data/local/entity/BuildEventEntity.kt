package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.vibecoding.android.domain.model.BuildOutcome
import com.vibecoding.android.domain.model.BuildType
import java.time.Instant

@Entity(
    tableName = "build_events",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["projectId"]),
        Index(value = ["createdAt"])
    ]
)
data class BuildEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val projectId: Long,
    val outcomeOrdinal: Int = BuildOutcome.SUCCESS.ordinal,
    val typeOrdinal: Int = BuildType.BUILD.ordinal,
    val durationMs: Long = 0L,
    val notes: String = "",
    val createdAt: Instant = Instant.now()
)
