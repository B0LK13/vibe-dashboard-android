package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Queued mutation that should be replayed against a remote/server data source
 * when the device has network connectivity.
 */
@Entity(tableName = "pending_mutations")
data class PendingMutationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val entityType: String,
    val mutationType: String,
    val payloadJson: String,
    val localRecordId: Long? = null,
    val createdAt: Instant = Instant.now(),
    val retryCount: Int = 0,
    val synced: Boolean = false
)
