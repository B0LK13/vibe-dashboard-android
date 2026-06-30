package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.SessionDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.repository.PendingMutationRepository
import com.vibecoding.android.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao,
    private val pendingMutationRepository: PendingMutationRepository,
    private val offlineSyncScheduler: OfflineSyncScheduler
) : SessionRepository {

    override suspend fun createSession(session: Session): Long {
        val id = sessionDao.insert(session.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.SESSION,
            mutationType = MutationType.CREATE,
            payload = session.copy(id = id),
            localRecordId = id
        )
        offlineSyncScheduler.schedule()
        return id
    }

    override suspend fun updateSession(session: Session) {
        sessionDao.update(session.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.SESSION,
            mutationType = MutationType.UPDATE,
            payload = session,
            localRecordId = session.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun deleteSession(session: Session) {
        sessionDao.delete(session.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.SESSION,
            mutationType = MutationType.DELETE,
            payload = session,
            localRecordId = session.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun getSessionById(id: Long): Session? {
        return sessionDao.getById(id)?.toDomain()
    }

    override fun getAllSessionsStream(): Flow<List<Session>> {
        return sessionDao.getAllStream().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getActiveSession(): Session? {
        return sessionDao.getActiveSession()?.toDomain()
    }

    override suspend fun getSessionsInRange(start: Instant, end: Instant): List<Session> {
        return sessionDao.getSessionsInRange(start, end).map { it.toDomain() }
    }

    override fun getSessionsInRangeStream(start: Instant, end: Instant): Flow<List<Session>> {
        return sessionDao.getSessionsInRangeStream(start, end).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getSessionCount(): Int {
        return sessionDao.getSessionCount()
    }

}
