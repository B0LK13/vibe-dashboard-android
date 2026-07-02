package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vibecoding.android.data.local.entity.TelemetryEventEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data access object for locally persisted telemetry events.
 */
@Dao
interface TelemetryEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: TelemetryEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<TelemetryEventEntity>)

    @Query("SELECT * FROM telemetry_events ORDER BY timestampEpochMillis DESC")
    fun getAllStream(): Flow<List<TelemetryEventEntity>>

    @Query("SELECT * FROM telemetry_events WHERE source = :source ORDER BY timestampEpochMillis DESC")
    fun getBySourceStream(source: String): Flow<List<TelemetryEventEntity>>

    @Query(
        """
        SELECT * FROM telemetry_events
        WHERE timestampEpochMillis >= :startEpochMillis AND timestampEpochMillis < :endEpochMillis
        ORDER BY timestampEpochMillis DESC
        """
    )
    suspend fun getInRange(startEpochMillis: Long, endEpochMillis: Long): List<TelemetryEventEntity>

    @Query("UPDATE telemetry_events SET processed = 1 WHERE id = :id")
    suspend fun markProcessed(id: String)

    @Query("SELECT COUNT(*) FROM telemetry_events WHERE id = :id")
    suspend fun countById(id: String): Int
}
