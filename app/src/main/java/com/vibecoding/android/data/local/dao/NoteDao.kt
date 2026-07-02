package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vibecoding.android.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Insert
    suspend fun insert(note: NoteEntity): Long

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): NoteEntity?

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun getAllStream(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE projectId = :projectId ORDER BY updatedAt DESC")
    fun getByProjectIdStream(projectId: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE typeOrdinal = :typeOrdinal ORDER BY updatedAt DESC")
    fun getByTypeStream(typeOrdinal: Int): Flow<List<NoteEntity>>

    @Query(
        """
        SELECT * FROM notes 
        WHERE title LIKE '%' || :query || '%' 
           OR content LIKE '%' || :query || '%' 
           OR tags LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
        """
    )
    suspend fun search(query: String): List<NoteEntity>

    @Query(
        """
        SELECT * FROM notes 
        WHERE tags LIKE '%' || :tag || '%'
        ORDER BY updatedAt DESC
        """
    )
    suspend fun getByTag(tag: String): List<NoteEntity>
}
