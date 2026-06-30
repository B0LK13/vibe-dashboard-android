package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vibecoding.android.data.local.entity.SessionEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface SessionDao {

    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Update
    suspend fun update(session: SessionEntity)

    @Delete
    suspend fun delete(session: SessionEntity)

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getById(id: Long): SessionEntity?

    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun getAllStream(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE endedAt IS NULL LIMIT 1")
    suspend fun getActiveSession(): SessionEntity?

    @Query("SELECT * FROM sessions WHERE startedAt >= :start AND startedAt < :end ORDER BY startedAt DESC")
    suspend fun getSessionsInRange(start: Instant, end: Instant): List<SessionEntity>

    @Query("SELECT * FROM sessions WHERE startedAt >= :start AND startedAt < :end ORDER BY startedAt DESC")
    fun getSessionsInRangeStream(start: Instant, end: Instant): Flow<List<SessionEntity>>

    @Query("SELECT COUNT(*) FROM sessions")
    suspend fun getSessionCount(): Int

    @Query("SELECT * FROM sessions")
    suspend fun getAll(): List<SessionEntity>
}
