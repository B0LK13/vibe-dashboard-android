package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.InsightDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.repository.InsightRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import com.vibecoding.android.domain.usecase.GenerateInsightsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InsightRepositoryImpl @Inject constructor(
    private val insightDao: InsightDao,
    private val generateInsightsUseCase: GenerateInsightsUseCase,
    private val pendingMutationRepository: PendingMutationRepository,
    private val offlineSyncScheduler: OfflineSyncScheduler
) : InsightRepository {

    override suspend fun saveInsight(insight: Insight): Long {
        val id = insightDao.insert(insight.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.INSIGHT,
            mutationType = MutationType.CREATE,
            payload = insight.copy(id = id),
            localRecordId = id
        )
        offlineSyncScheduler.schedule()
        return id
    }

    override suspend fun saveInsights(insights: List<Insight>): List<Long> {
        val ids = insightDao.insertAll(insights.map { it.toEntity() })
        insights.zip(ids) { insight, id ->
            pendingMutationRepository.queue(
                entityType = EntityType.INSIGHT,
                mutationType = MutationType.CREATE,
                payload = insight.copy(id = id),
                localRecordId = id
            )
        }
        offlineSyncScheduler.schedule()
        return ids
    }

    override suspend fun markAsRead(insight: Insight) {
        val updated = insight.copy(isRead = true)
        insightDao.update(updated.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.INSIGHT,
            mutationType = MutationType.COMPLETE,
            payload = updated,
            localRecordId = insight.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun deleteInsight(insight: Insight) {
        insightDao.delete(insight.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.INSIGHT,
            mutationType = MutationType.DELETE,
            payload = insight,
            localRecordId = insight.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun deleteInsightsGeneratedBefore(before: Instant) {
        insightDao.deleteGeneratedBefore(before)
    }

    override fun getAllInsightsStream(): Flow<List<Insight>> {
        return insightDao.getAllStream().map { list -> list.map { it.toDomain() } }
    }

    override fun getUnreadInsightsStream(limit: Int): Flow<List<Insight>> {
        return insightDao.getUnreadStream(limit).map { list -> list.map { it.toDomain() } }
    }

    override fun getUnreadCountStream(): Flow<Int> {
        return insightDao.getUnreadCountStream()
    }

    override suspend fun regenerateInsightsFromSessions(sessions: List<Session>): List<Insight> {
        val newInsights = generateInsightsUseCase.generate(sessions)
        if (newInsights.isNotEmpty()) {
            saveInsights(newInsights)
        }
        return newInsights
    }
}
