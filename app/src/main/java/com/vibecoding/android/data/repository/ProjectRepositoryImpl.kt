package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.ProjectDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.repository.PendingMutationRepository
import com.vibecoding.android.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao,
    private val pendingMutationRepository: PendingMutationRepository,
    private val offlineSyncScheduler: OfflineSyncScheduler
) : ProjectRepository {

    override suspend fun createProject(project: Project): Long {
        val id = projectDao.insert(project.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.PROJECT,
            mutationType = MutationType.CREATE,
            payload = project.copy(id = id),
            localRecordId = id
        )
        offlineSyncScheduler.schedule()
        return id
    }

    override suspend fun updateProject(project: Project) {
        projectDao.update(project.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.PROJECT,
            mutationType = MutationType.UPDATE,
            payload = project,
            localRecordId = project.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun deleteProject(project: Project) {
        projectDao.delete(project.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.PROJECT,
            mutationType = MutationType.DELETE,
            payload = project,
            localRecordId = project.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun getProjectById(id: Long): Project? {
        return projectDao.getById(id)?.toDomain()
    }

    override fun getAllProjectsStream(): Flow<List<Project>> {
        return projectDao.getAllStream().map { list -> list.map { it.toDomain() } }
    }

    override fun getActiveProjectsStream(): Flow<List<Project>> {
        return projectDao.getActiveStream().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getMostRecentlyActiveProject(): Project? {
        return projectDao.getMostRecentlyActive()?.toDomain()
    }
}
