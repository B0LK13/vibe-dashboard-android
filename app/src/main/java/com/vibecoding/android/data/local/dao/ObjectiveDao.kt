package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vibecoding.android.data.local.entity.ObjectiveEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ObjectiveDao {

    @Insert
    suspend fun insert(objective: ObjectiveEntity): Long

    @Update
    suspend fun update(objective: ObjectiveEntity)

    @Delete
    suspend fun delete(objective: ObjectiveEntity)

    @Query("SELECT * FROM objectives WHERE id = :id")
    suspend fun getById(id: Long): ObjectiveEntity?

    @Query("SELECT * FROM objectives ORDER BY updatedAt DESC")
    fun getAllStream(): Flow<List<ObjectiveEntity>>

    @Query("SELECT * FROM objectives WHERE projectId = :projectId ORDER BY updatedAt DESC")
    fun getByProjectIdStream(projectId: Long): Flow<List<ObjectiveEntity>>

    @Query("SELECT * FROM objectives WHERE statusOrdinal = :statusOrdinal ORDER BY updatedAt DESC")
    fun getByStatusStream(statusOrdinal: Int): Flow<List<ObjectiveEntity>>

    @Query(
        """
        SELECT * FROM objectives 
        WHERE projectId = :projectId AND statusOrdinal = :statusOrdinal 
        ORDER BY updatedAt DESC
        """
    )
    fun getByProjectAndStatusStream(projectId: Long, statusOrdinal: Int): Flow<List<ObjectiveEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM objectives 
        WHERE projectId = :projectId AND statusOrdinal = :statusOrdinal
        """
    )
    suspend fun countByProjectAndStatus(projectId: Long, statusOrdinal: Int): Int

    @Query(
        """
        SELECT * FROM objectives 
        WHERE title LIKE '%' || :query || '%' 
           OR description LIKE '%' || :query || '%' 
        ORDER BY updatedAt DESC
        """
    )
    suspend fun search(query: String): List<ObjectiveEntity>
}
