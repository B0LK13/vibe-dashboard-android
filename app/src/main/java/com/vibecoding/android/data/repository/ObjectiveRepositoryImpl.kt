package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.ObjectiveDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.repository.ObjectiveRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ObjectiveRepositoryImpl @Inject constructor(
    private val objectiveDao: ObjectiveDao,
    private val pendingMutationRepository: PendingMutationRepository,
    private val offlineSyncScheduler: OfflineSyncScheduler
) : ObjectiveRepository {

    override suspend fun createObjective(objective: Objective): Long {
        val id = objectiveDao.insert(objective.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.OBJECTIVE,
            mutationType = MutationType.CREATE,
            payload = objective.copy(id = id),
            localRecordId = id
        )
        offlineSyncScheduler.schedule()
        return id
    }

    override suspend fun updateObjective(objective: Objective) {
        objectiveDao.update(objective.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.OBJECTIVE,
            mutationType = MutationType.UPDATE,
            payload = objective,
            localRecordId = objective.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun deleteObjective(objective: Objective) {
        objectiveDao.delete(objective.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.OBJECTIVE,
            mutationType = MutationType.DELETE,
            payload = objective,
            localRecordId = objective.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun getObjectiveById(id: Long): Objective? {
        return objectiveDao.getById(id)?.toDomain()
    }

    override fun getAllObjectivesStream(): Flow<List<Objective>> {
        return objectiveDao.getAllStream().map { list -> list.map { it.toDomain() } }
    }

    override fun getObjectivesByProjectStream(projectId: Long): Flow<List<Objective>> {
        return objectiveDao.getByProjectIdStream(projectId).map { list -> list.map { it.toDomain() } }
    }

    override fun getObjectivesByStatusStream(statusOrdinal: Int): Flow<List<Objective>> {
        return objectiveDao.getByStatusStream(statusOrdinal).map { list -> list.map { it.toDomain() } }
    }

    override fun getObjectivesByProjectAndStatusStream(
        projectId: Long,
        statusOrdinal: Int
    ): Flow<List<Objective>> {
        return objectiveDao.getByProjectAndStatusStream(projectId, statusOrdinal)
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun countObjectivesByProjectAndStatus(projectId: Long, statusOrdinal: Int): Int {
        return objectiveDao.countByProjectAndStatus(projectId, statusOrdinal)
    }

    override suspend fun searchObjectives(query: String): List<Objective> {
        return objectiveDao.search(query.trim()).map { it.toDomain() }
    }
}
