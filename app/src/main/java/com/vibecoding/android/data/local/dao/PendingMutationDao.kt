package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vibecoding.android.data.local.entity.PendingMutationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingMutationDao {

    @Insert
    suspend fun insert(mutation: PendingMutationEntity): Long

    @Update
    suspend fun update(mutation: PendingMutationEntity)

    @Delete
    suspend fun delete(mutation: PendingMutationEntity)

    @Query("SELECT * FROM pending_mutations WHERE synced = 0 ORDER BY createdAt ASC")
    suspend fun getPending(): List<PendingMutationEntity>

    @Query("SELECT * FROM pending_mutations WHERE synced = 0 ORDER BY createdAt ASC")
    fun getPendingStream(): Flow<List<PendingMutationEntity>>

    @Query("DELETE FROM pending_mutations WHERE synced = 1")
    suspend fun deleteSynced()

    @Query("SELECT COUNT(*) FROM pending_mutations WHERE synced = 0")
    suspend fun pendingCount(): Int

    @Query("SELECT COUNT(*) FROM pending_mutations WHERE synced = 0")
    fun pendingCountStream(): Flow<Int>
}
