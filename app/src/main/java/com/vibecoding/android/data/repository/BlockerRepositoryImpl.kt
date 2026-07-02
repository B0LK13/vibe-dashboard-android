package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.BlockerDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.repository.BlockerRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlockerRepositoryImpl @Inject constructor(
    private val blockerDao: BlockerDao,
    private val pendingMutationRepository: PendingMutationRepository,
    private val offlineSyncScheduler: OfflineSyncScheduler
) : BlockerRepository {

    override suspend fun createBlocker(blocker: Blocker): Long {
        val id = blockerDao.insert(blocker.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.BLOCKER,
            mutationType = MutationType.CREATE,
            payload = blocker.copy(id = id),
            localRecordId = id
        )
        offlineSyncScheduler.schedule()
        return id
    }

    override suspend fun updateBlocker(blocker: Blocker) {
        blockerDao.update(blocker.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.BLOCKER,
            mutationType = MutationType.UPDATE,
            payload = blocker,
            localRecordId = blocker.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun deleteBlocker(blocker: Blocker) {
        blockerDao.delete(blocker.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.BLOCKER,
            mutationType = MutationType.DELETE,
            payload = blocker,
            localRecordId = blocker.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun getBlockerById(id: Long): Blocker? {
        return blockerDao.getById(id)?.toDomain()
    }

    override fun getBlockersBySessionStream(sessionId: Long): Flow<List<Blocker>> {
        return blockerDao.getBySessionIdStream(sessionId).map { list -> list.map { it.toDomain() } }
    }

    override fun getAllBlockersStream(): Flow<List<Blocker>> {
        return blockerDao.getAllStream().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getBlockersInRange(start: java.time.Instant, end: java.time.Instant): List<Blocker> {
        return blockerDao.getInRange(start, end).map { it.toDomain() }
    }

    override suspend fun getRecentBlockers(limit: Int): List<Blocker> {
        return blockerDao.getRecent(limit).map { it.toDomain() }
    }

    override suspend fun aggregateBlockersByCategory(
        start: java.time.Instant,
        end: java.time.Instant
    ): Map<BlockerCategory, BlockerRepository.BlockerAggregate> {
        return blockerDao.aggregateByCategory(start, end)
            .map { raw ->
                val category = BlockerCategory.entries.getOrElse(raw.categoryOrdinal) { BlockerCategory.UNKNOWN }
                category to BlockerRepository.BlockerAggregate(
                    category = category,
                    count = raw.count,
                    totalTimeLostMinutes = raw.totalTimeLost
                )
            }
            .toMap()
    }
}
