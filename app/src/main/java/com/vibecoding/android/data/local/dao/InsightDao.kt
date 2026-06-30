package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vibecoding.android.data.local.entity.InsightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InsightDao {

    @Insert
    suspend fun insert(insight: InsightEntity): Long

    @Insert
    suspend fun insertAll(insights: List<InsightEntity>): List<Long>

    @Update
    suspend fun update(insight: InsightEntity)

    @Delete
    suspend fun delete(insight: InsightEntity)

    @Query("SELECT * FROM insights ORDER BY generatedAt DESC")
    fun getAllStream(): Flow<List<InsightEntity>>

    @Query("SELECT * FROM insights WHERE isRead = 0 ORDER BY generatedAt DESC LIMIT :limit")
    fun getUnreadStream(limit: Int): Flow<List<InsightEntity>>

    @Query("SELECT * FROM insights WHERE id = :id")
    suspend fun getById(id: Long): InsightEntity?

    @Query("DELETE FROM insights WHERE generatedAt < :before")
    suspend fun deleteGeneratedBefore(before: java.time.Instant)

    @Query("SELECT COUNT(*) FROM insights WHERE isRead = 0")
    fun getUnreadCountStream(): Flow<Int>
}
