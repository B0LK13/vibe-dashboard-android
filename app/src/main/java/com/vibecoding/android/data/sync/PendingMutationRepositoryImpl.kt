package com.vibecoding.android.data.sync

import com.vibecoding.android.data.local.dao.PendingMutationDao
import com.vibecoding.android.data.local.entity.PendingMutationEntity
import com.vibecoding.android.domain.repository.PendingMutationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PendingMutationRepositoryImpl @Inject constructor(
    private val pendingMutationDao: PendingMutationDao
) : PendingMutationRepository {

    override suspend fun queue(
        entityType: EntityType,
        mutationType: MutationType,
        payload: Any,
        localRecordId: Long?
    ): Long {
        val entity = PendingMutationEntity(
            entityType = entityType.name,
            mutationType = mutationType.name,
            payloadJson = MutationPayloadSerializer.gson.toJson(payload),
            localRecordId = localRecordId
        )
        return pendingMutationDao.insert(entity)
    }

    override suspend fun getPending(): List<PendingMutationEntity> {
        return pendingMutationDao.getPending()
    }

    override fun getPendingStream(): Flow<List<PendingMutationEntity>> {
        return pendingMutationDao.getPendingStream()
    }

    override suspend fun pendingCount(): Int {
        return pendingMutationDao.pendingCount()
    }

    override fun pendingCountStream(): Flow<Int> {
        return pendingMutationDao.pendingCountStream()
    }

    override suspend fun markSynced(mutation: PendingMutationEntity) {
        pendingMutationDao.update(mutation.copy(synced = true))
    }

    override suspend fun incrementRetry(mutation: PendingMutationEntity) {
        pendingMutationDao.update(mutation.copy(retryCount = mutation.retryCount + 1))
    }

    override suspend fun delete(mutation: PendingMutationEntity) {
        pendingMutationDao.delete(mutation)
    }

    override suspend fun deleteSynced() {
        pendingMutationDao.deleteSynced()
    }
}
