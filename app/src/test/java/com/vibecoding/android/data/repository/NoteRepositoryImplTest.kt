package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.NoteDao
import com.vibecoding.android.data.local.entity.NoteEntity
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Note
import com.vibecoding.android.domain.model.NoteType
import com.vibecoding.android.domain.repository.PendingMutationRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class NoteRepositoryImplTest {

    private val noteDao: NoteDao = mockk(relaxed = true)
    private val pendingMutationRepository: PendingMutationRepository = mockk(relaxed = true)
    private val offlineSyncScheduler: OfflineSyncScheduler = mockk(relaxed = true)

    private lateinit var repository: NoteRepositoryImpl

    @Before
    fun setup() {
        repository = NoteRepositoryImpl(
            noteDao = noteDao,
            pendingMutationRepository = pendingMutationRepository,
            offlineSyncScheduler = offlineSyncScheduler
        )
        every { offlineSyncScheduler.schedule() } just Runs
    }

    @Test
    fun `createNote inserts entity and returns id`() = runTest {
        val note = sampleNote()
        coEvery { noteDao.insert(any()) } returns 9L

        val id = repository.createNote(note)

        assertEquals(9L, id)
        coVerify(exactly = 1) { noteDao.insert(match { it.title == "Room ADR" }) }
        coVerify(exactly = 1) { pendingMutationRepository.queue(any(), any(), any(), any()) }
        coVerify(exactly = 1) { offlineSyncScheduler.schedule() }
    }

    @Test
    fun `updateNote updates entity`() = runTest {
        val note = sampleNote(id = 3L, title = "Updated")
        coEvery { noteDao.update(any()) } just Runs

        repository.updateNote(note)

        coVerify(exactly = 1) { noteDao.update(match { it.id == 3L && it.title == "Updated" }) }
    }

    @Test
    fun `deleteNote deletes entity`() = runTest {
        val note = sampleNote(id = 4L)
        coEvery { noteDao.delete(any()) } just Runs

        repository.deleteNote(note)

        coVerify(exactly = 1) { noteDao.delete(match { it.id == 4L }) }
    }

    @Test
    fun `getNoteById returns mapped note`() = runTest {
        val entity = sampleNoteEntity(id = 2L, title = "Find Me")
        coEvery { noteDao.getById(2L) } returns entity

        val result = repository.getNoteById(2L)

        assertEquals("Find Me", result?.title)
        assertEquals(NoteType.ADR, result?.type)
    }

    @Test
    fun `getNoteById returns null when not found`() = runTest {
        coEvery { noteDao.getById(99L) } returns null

        val result = repository.getNoteById(99L)

        assertNull(result)
    }

    @Test
    fun `getAllNotesStream emits mapped list`() = runTest {
        every { noteDao.getAllStream() } returns flowOf(
            listOf(
                sampleNoteEntity(id = 1L, title = "Alpha"),
                sampleNoteEntity(id = 2L, title = "Beta")
            )
        )

        val result = repository.getAllNotesStream().first()

        assertEquals(2, result.size)
        assertEquals("Alpha", result[0].title)
        assertEquals("Beta", result[1].title)
    }

    @Test
    fun `getNotesByProjectStream emits project notes`() = runTest {
        every { noteDao.getByProjectIdStream(7L) } returns flowOf(
            listOf(sampleNoteEntity(id = 1L, projectId = 7L))
        )

        val result = repository.getNotesByProjectStream(7L).first()

        assertEquals(1, result.size)
        assertEquals(7L, result[0].projectId)
    }

    @Test
    fun `getNotesByTypeStream emits typed notes`() = runTest {
        every { noteDao.getByTypeStream(NoteType.DEBUG.ordinal) } returns flowOf(
            listOf(sampleNoteEntity(id = 1L, typeOrdinal = NoteType.DEBUG.ordinal))
        )

        val result = repository.getNotesByTypeStream(NoteType.DEBUG.ordinal).first()

        assertEquals(1, result.size)
        assertEquals(NoteType.DEBUG, result[0].type)
    }

    @Test
    fun `searchNotes returns mapped results`() = runTest {
        coEvery { noteDao.search("anr") } returns listOf(
            sampleNoteEntity(id = 1L, title = "ANR fix")
        )

        val result = repository.searchNotes("anr")

        assertEquals(1, result.size)
        assertEquals("ANR fix", result[0].title)
    }

    @Test
    fun `getNotesByTag returns mapped results`() = runTest {
        coEvery { noteDao.getByTag("compose") } returns listOf(
            sampleNoteEntity(id = 1L, tags = "compose,ui")
        )

        val result = repository.getNotesByTag("compose")

        assertEquals(1, result.size)
        assertEquals(listOf("compose", "ui"), result[0].tags)
    }

    private fun sampleNote(
        id: Long = 0L,
        title: String = "Room ADR"
    ) = Note(
        id = id,
        title = title,
        content = "Use Room for offline persistence.",
        type = NoteType.ADR,
        tags = listOf("room", "architecture"),
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )

    private fun sampleNoteEntity(
        id: Long = 0L,
        title: String = "Room ADR",
        typeOrdinal: Int = NoteType.ADR.ordinal,
        projectId: Long? = null,
        tags: String = "room,architecture"
    ) = NoteEntity(
        id = id,
        title = title,
        content = "Use Room for offline persistence.",
        typeOrdinal = typeOrdinal,
        tags = tags,
        projectId = projectId,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )
}
