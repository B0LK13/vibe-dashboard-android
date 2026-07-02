package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.BuildEventDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.BuildEvent
import com.vibecoding.android.domain.model.BuildOutcome
import com.vibecoding.android.domain.repository.BuildEventRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BuildEventRepositoryImpl @Inject constructor(
    private val buildEventDao: BuildEventDao,
    private val pendingMutationRepository: PendingMutationRepository,
    private val offlineSyncScheduler: OfflineSyncScheduler
) : BuildEventRepository {

    override suspend fun createBuildEvent(event: BuildEvent): Long {
        val id = buildEventDao.insert(event.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.BUILD_EVENT,
            mutationType = MutationType.CREATE,
            payload = event.copy(id = id),
            localRecordId = id
        )
        offlineSyncScheduler.schedule()
        return id
    }

    override suspend fun deleteBuildEvent(event: BuildEvent) {
        buildEventDao.delete(event.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.BUILD_EVENT,
            mutationType = MutationType.DELETE,
            payload = event,
            localRecordId = event.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun getBuildEventById(id: Long): BuildEvent? {
        return buildEventDao.getById(id)?.toDomain()
    }

    override fun getBuildEventsByProjectStream(projectId: Long): Flow<List<BuildEvent>> {
        return buildEventDao.getByProjectStream(projectId).map { list -> list.map { it.toDomain() } }
    }

    override fun getAllBuildEventsStream(): Flow<List<BuildEvent>> {
        return buildEventDao.getAllStream().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getBuildEventsInRange(start: java.time.Instant, end: java.time.Instant): List<BuildEvent> {
        return buildEventDao.getInRange(start, end).map { it.toDomain() }
    }

    override suspend fun getRecentBuildEvents(limit: Int): List<BuildEvent> {
        return buildEventDao.getRecent(limit).map { it.toDomain() }
    }

    override suspend fun aggregateBuildEventsByProjectAndOutcome(
        start: java.time.Instant,
        end: java.time.Instant
    ): Map<Long, Map<BuildOutcome, Int>> {
        return buildEventDao.aggregateByProjectAndOutcome(start, end)
            .groupBy { it.projectId }
            .mapValues { entry ->
                entry.value.associate { raw ->
                    val outcome = BuildOutcome.entries.getOrElse(raw.outcomeOrdinal) { BuildOutcome.SUCCESS }
                    outcome to raw.count
                }
            }
    }
}
