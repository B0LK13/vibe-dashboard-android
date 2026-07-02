package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vibecoding.android.data.local.entity.BlockerEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface BlockerDao {

    @Insert
    suspend fun insert(blocker: BlockerEntity): Long

    @Update
    suspend fun update(blocker: BlockerEntity)

    @Delete
    suspend fun delete(blocker: BlockerEntity)

    @Query("SELECT * FROM blockers WHERE id = :id")
    suspend fun getById(id: Long): BlockerEntity?

    @Query("SELECT * FROM blockers WHERE sessionId = :sessionId ORDER BY createdAt DESC")
    fun getBySessionIdStream(sessionId: Long): Flow<List<BlockerEntity>>

    @Query("SELECT * FROM blockers ORDER BY createdAt DESC")
    fun getAllStream(): Flow<List<BlockerEntity>>

    @Query("SELECT * FROM blockers WHERE createdAt >= :start AND createdAt < :end ORDER BY createdAt DESC")
    suspend fun getInRange(start: Instant, end: Instant): List<BlockerEntity>

    @Query("SELECT * FROM blockers ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<BlockerEntity>

    @Query(
        """
        SELECT categoryOrdinal, COUNT(*) as count, SUM(timeLostMinutes) as totalTimeLost
        FROM blockers
        WHERE createdAt >= :start AND createdAt < :end
        GROUP BY categoryOrdinal
        ORDER BY totalTimeLost DESC
        """
    )
    suspend fun aggregateByCategory(
        start: Instant,
        end: Instant
    ): List<BlockerAggregate>

    data class BlockerAggregate(
        val categoryOrdinal: Int,
        val count: Int,
        val totalTimeLost: Int
    )
}
