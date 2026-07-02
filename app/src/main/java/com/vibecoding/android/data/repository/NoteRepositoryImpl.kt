package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.NoteDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Note
import com.vibecoding.android.domain.repository.NoteRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao,
    private val pendingMutationRepository: PendingMutationRepository,
    private val offlineSyncScheduler: OfflineSyncScheduler
) : NoteRepository {

    override suspend fun createNote(note: Note): Long {
        val id = noteDao.insert(note.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.NOTE,
            mutationType = MutationType.CREATE,
            payload = note.copy(id = id),
            localRecordId = id
        )
        offlineSyncScheduler.schedule()
        return id
    }

    override suspend fun updateNote(note: Note) {
        noteDao.update(note.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.NOTE,
            mutationType = MutationType.UPDATE,
            payload = note,
            localRecordId = note.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun deleteNote(note: Note) {
        noteDao.delete(note.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.NOTE,
            mutationType = MutationType.DELETE,
            payload = note,
            localRecordId = note.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun getNoteById(id: Long): Note? {
        return noteDao.getById(id)?.toDomain()
    }

    override fun getAllNotesStream(): Flow<List<Note>> {
        return noteDao.getAllStream().map { list -> list.map { it.toDomain() } }
    }

    override fun getNotesByProjectStream(projectId: Long): Flow<List<Note>> {
        return noteDao.getByProjectIdStream(projectId).map { list -> list.map { it.toDomain() } }
    }

    override fun getNotesByTypeStream(typeOrdinal: Int): Flow<List<Note>> {
        return noteDao.getByTypeStream(typeOrdinal).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun searchNotes(query: String): List<Note> {
        return noteDao.search(query.trim()).map { it.toDomain() }
    }

    override suspend fun getNotesByTag(tag: String): List<Note> {
        return noteDao.getByTag(tag.trim()).map { it.toDomain() }
    }
}
