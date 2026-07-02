package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    tableName = "projects",
    indices = [Index(value = ["name"], unique = true)]
)
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val description: String = "",
    val packageName: String = "",
    val statusOrdinal: Int = 0, // ProjectStatus.ACTIVE
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
