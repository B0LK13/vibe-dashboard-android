package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vibecoding.android.data.local.entity.AiPromptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiPromptDao {

    @Insert
    suspend fun insert(prompt: AiPromptEntity): Long

    @Update
    suspend fun update(prompt: AiPromptEntity)

    @Delete
    suspend fun delete(prompt: AiPromptEntity)

    @Query("SELECT * FROM ai_prompts WHERE id = :id")
    suspend fun getById(id: Long): AiPromptEntity?

    @Query("SELECT * FROM ai_prompts ORDER BY createdAt DESC")
    fun getAllStream(): Flow<List<AiPromptEntity>>

    @Query("SELECT * FROM ai_prompts WHERE sessionId = :sessionId ORDER BY createdAt DESC")
    fun getBySessionIdStream(sessionId: Long): Flow<List<AiPromptEntity>>

    @Query("SELECT * FROM ai_prompts WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoritesStream(): Flow<List<AiPromptEntity>>

    @Query("SELECT * FROM ai_prompts WHERE title LIKE '%' || :query || '%' OR promptText LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    suspend fun search(query: String): List<AiPromptEntity>

    @Query("SELECT * FROM ai_prompts WHERE rating > 0 ORDER BY rating DESC, usesCount DESC LIMIT :limit")
    fun getTopRatedStream(limit: Int): Flow<List<AiPromptEntity>>

    @Query("SELECT * FROM ai_prompts ORDER BY usesCount DESC, rating DESC LIMIT :limit")
    fun getMostUsedStream(limit: Int): Flow<List<AiPromptEntity>>

    @Query("UPDATE ai_prompts SET usesCount = usesCount + 1 WHERE id = :id")
    suspend fun incrementUsesCount(id: Long)
}
