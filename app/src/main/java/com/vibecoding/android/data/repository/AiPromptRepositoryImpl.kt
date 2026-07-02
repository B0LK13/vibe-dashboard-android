package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.AiPromptDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.repository.AiPromptRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiPromptRepositoryImpl @Inject constructor(
    private val aiPromptDao: AiPromptDao,
    private val pendingMutationRepository: PendingMutationRepository,
    private val offlineSyncScheduler: OfflineSyncScheduler
) : AiPromptRepository {

    override suspend fun createPrompt(prompt: AiPrompt): Long {
        val id = aiPromptDao.insert(prompt.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.AI_PROMPT,
            mutationType = MutationType.CREATE,
            payload = prompt.copy(id = id),
            localRecordId = id
        )
        offlineSyncScheduler.schedule()
        return id
    }

    override suspend fun updatePrompt(prompt: AiPrompt) {
        aiPromptDao.update(prompt.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.AI_PROMPT,
            mutationType = MutationType.UPDATE,
            payload = prompt,
            localRecordId = prompt.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun deletePrompt(prompt: AiPrompt) {
        aiPromptDao.delete(prompt.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.AI_PROMPT,
            mutationType = MutationType.DELETE,
            payload = prompt,
            localRecordId = prompt.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun getPromptById(id: Long): AiPrompt? {
        return aiPromptDao.getById(id)?.toDomain()
    }

    override fun getAllPromptsStream(): Flow<List<AiPrompt>> {
        return aiPromptDao.getAllStream().map { list -> list.map { it.toDomain() } }
    }

    override fun getPromptsBySessionStream(sessionId: Long): Flow<List<AiPrompt>> {
        return aiPromptDao.getBySessionIdStream(sessionId).map { list -> list.map { it.toDomain() } }
    }

    override fun getFavoritePromptsStream(): Flow<List<AiPrompt>> {
        return aiPromptDao.getFavoritesStream().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun searchPrompts(query: String): List<AiPrompt> {
        return aiPromptDao.search(query).map { it.toDomain() }
    }

    override fun getTopRatedPromptsStream(limit: Int): Flow<List<AiPrompt>> {
        return aiPromptDao.getTopRatedStream(limit).map { list -> list.map { it.toDomain() } }
    }

    override fun getMostUsedPromptsStream(limit: Int): Flow<List<AiPrompt>> {
        return aiPromptDao.getMostUsedStream(limit).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun incrementUsesCount(id: Long) {
        aiPromptDao.incrementUsesCount(id)
    }
}
