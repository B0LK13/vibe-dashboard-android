package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    suspend fun createNote(note: Note): Long
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun getNoteById(id: Long): Note?
    fun getAllNotesStream(): Flow<List<Note>>
    fun getNotesByProjectStream(projectId: Long): Flow<List<Note>>
    fun getNotesByTypeStream(typeOrdinal: Int): Flow<List<Note>>
    suspend fun searchNotes(query: String): List<Note>
    suspend fun getNotesByTag(tag: String): List<Note>
}
