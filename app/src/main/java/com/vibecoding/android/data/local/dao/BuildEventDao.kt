package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.vibecoding.android.data.local.entity.BuildEventEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface BuildEventDao {

    @Insert
    suspend fun insert(event: BuildEventEntity): Long

    @Delete
    suspend fun delete(event: BuildEventEntity)

    @Query("SELECT * FROM build_events WHERE id = :id")
    suspend fun getById(id: Long): BuildEventEntity?

    @Query("SELECT * FROM build_events WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getByProjectStream(projectId: Long): Flow<List<BuildEventEntity>>

    @Query("SELECT * FROM build_events ORDER BY createdAt DESC")
    fun getAllStream(): Flow<List<BuildEventEntity>>

    @Query("SELECT * FROM build_events WHERE createdAt >= :start AND createdAt < :end ORDER BY createdAt DESC")
    suspend fun getInRange(start: Instant, end: Instant): List<BuildEventEntity>

    @Query("SELECT * FROM build_events ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<BuildEventEntity>

    @Query(
        """
        SELECT projectId, outcomeOrdinal, COUNT(*) as count
        FROM build_events
        WHERE createdAt >= :start AND createdAt < :end
        GROUP BY projectId, outcomeOrdinal
        """
    )
    suspend fun aggregateByProjectAndOutcome(
        start: Instant,
        end: Instant
    ): List<BuildEventAggregate>

    data class BuildEventAggregate(
        val projectId: Long,
        val outcomeOrdinal: Int,
        val count: Int
    )
}
