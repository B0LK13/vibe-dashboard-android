package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.AiPrompt
import kotlinx.coroutines.flow.Flow

interface AiPromptRepository {
    suspend fun createPrompt(prompt: AiPrompt): Long
    suspend fun updatePrompt(prompt: AiPrompt)
    suspend fun deletePrompt(prompt: AiPrompt)
    suspend fun getPromptById(id: Long): AiPrompt?
    fun getAllPromptsStream(): Flow<List<AiPrompt>>
    fun getPromptsBySessionStream(sessionId: Long): Flow<List<AiPrompt>>
    fun getFavoritePromptsStream(): Flow<List<AiPrompt>>
    suspend fun searchPrompts(query: String): List<AiPrompt>
    fun getTopRatedPromptsStream(limit: Int): Flow<List<AiPrompt>>
    fun getMostUsedPromptsStream(limit: Int): Flow<List<AiPrompt>>
    suspend fun incrementUsesCount(id: Long)
}
