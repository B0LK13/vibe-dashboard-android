package com.vibecoding.android.domain.repository

import com.vibecoding.android.data.local.entity.PendingMutationEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import kotlinx.coroutines.flow.Flow

interface PendingMutationRepository {
    suspend fun queue(
        entityType: EntityType,
        mutationType: MutationType,
        payload: Any,
        localRecordId: Long? = null
    ): Long

    suspend fun getPending(): List<PendingMutationEntity>
    fun getPendingStream(): Flow<List<PendingMutationEntity>>
    suspend fun pendingCount(): Int
    fun pendingCountStream(): Flow<Int>
    suspend fun markSynced(mutation: PendingMutationEntity)
    suspend fun incrementRetry(mutation: PendingMutationEntity)
    suspend fun delete(mutation: PendingMutationEntity)
    suspend fun deleteSynced()
}
