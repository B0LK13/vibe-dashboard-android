package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.vibecoding.android.data.local.entity.RouterAnalyticsEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface RouterAnalyticsDao {

    @Insert
    suspend fun insert(event: RouterAnalyticsEntity): Long

    @Query("SELECT * FROM router_analytics ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<RouterAnalyticsEntity>

    @Query("SELECT * FROM router_analytics ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentStream(limit: Int): Flow<List<RouterAnalyticsEntity>>

    @Query("DELETE FROM router_analytics WHERE createdAt < :before")
    suspend fun deleteOlderThan(before: Instant)

    @Query("SELECT COUNT(*) FROM router_analytics")
    suspend fun count(): Int
}
