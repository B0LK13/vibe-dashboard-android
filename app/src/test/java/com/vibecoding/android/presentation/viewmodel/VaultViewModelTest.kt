package com.vibecoding.android.presentation.viewmodel

import com.vibecoding.android.domain.model.Note
import com.vibecoding.android.domain.model.NoteType
import com.vibecoding.android.domain.repository.NoteRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VaultViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val repository: NoteRepository = mockk(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { repository.getAllNotesStream() } returns flowOf(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is empty and not loading`() = runTest(testDispatcher) {
        val viewModel = VaultViewModel(repository)

        val state = viewModel.uiState.first()
        assertEquals(emptyList<Note>(), state.notes)
        assertEquals("", state.searchQuery)
        assertNull(state.selectedType)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertFalse(state.isAddEditDialogVisible)
        assertNull(state.noteToEdit)
    }

    @Test
    fun `search query change updates state`() = runTest(testDispatcher) {
        val viewModel = VaultViewModel(repository)

        viewModel.onSearchQueryChange("compose")

        assertEquals("compose", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun `select type updates state`() = runTest(testDispatcher) {
        val viewModel = VaultViewModel(repository)

        viewModel.selectType(NoteType.DEBUG)

        assertEquals(NoteType.DEBUG, viewModel.uiState.value.selectedType)

        viewModel.selectType(NoteType.DEBUG)

        assertNull(viewModel.uiState.value.selectedType)
    }

    @Test
    fun `show add dialog reveals empty dialog state`() = runTest(testDispatcher) {
        val viewModel = VaultViewModel(repository)

        viewModel.showAddDialog()

        val state = viewModel.uiState.value
        assertTrue(state.isAddEditDialogVisible)
        assertNull(state.noteToEdit)
    }

    @Test
    fun `show edit dialog reveals note to edit`() = runTest(testDispatcher) {
        val viewModel = VaultViewModel(repository)
        val note = sampleNote(id = 7L)

        viewModel.showEditDialog(note)

        val state = viewModel.uiState.value
        assertTrue(state.isAddEditDialogVisible)
        assertEquals(note, state.noteToEdit)
    }

    @Test
    fun `dismiss dialog hides dialog state`() = runTest(testDispatcher) {
        val viewModel = VaultViewModel(repository)
        viewModel.showAddDialog()

        viewModel.dismissDialog()

        val state = viewModel.uiState.value
        assertFalse(state.isAddEditDialogVisible)
        assertNull(state.noteToEdit)
    }

    @Test
    fun `save new note calls repository create`() = runTest(testDispatcher) {
        val viewModel = VaultViewModel(repository)
        coEvery { repository.createNote(any()) } returns 42L

        viewModel.saveNote(
            title = "Gradle Versions",
            content = "Use version catalogs for dependency management.",
            type = NoteType.LEARNING,
            tags = listOf("gradle", "build")
        )
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.createNote(
                match {
                    it.title == "Gradle Versions" &&
                        it.content == "Use version catalogs for dependency management." &&
                        it.type == NoteType.LEARNING &&
                        it.tags == listOf("gradle", "build") &&
                        it.id == 0L
                }
            )
        }
    }

    @Test
    fun `save existing note calls repository update`() = runTest(testDispatcher) {
        val existing = sampleNote(id = 3L, title = "Old")
        val viewModel = VaultViewModel(repository)
        viewModel.showEditDialog(existing)
        coEvery { repository.updateNote(any()) } just Runs

        viewModel.saveNote(
            title = "Updated",
            content = "Updated content.",
            type = NoteType.SNIPPET,
            tags = emptyList()
        )
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.updateNote(
                match {
                    it.id == 3L &&
                        it.title == "Updated" &&
                        it.content == "Updated content." &&
                        it.type == NoteType.SNIPPET &&
                        it.tags.isEmpty()
                }
            )
        }
    }

    @Test
    fun `delete note calls repository delete`() = runTest(testDispatcher) {
        val viewModel = VaultViewModel(repository)
        val note = sampleNote(id = 5L)
        coEvery { repository.deleteNote(any()) } just Runs

        viewModel.deleteNote(note)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.deleteNote(note) }
    }

    @Test
    fun `filtered notes apply search and type`() = runTest(testDispatcher) {
        val notes = listOf(
            sampleNote(id = 1L, title = "Compose lazy list", type = NoteType.SNIPPET),
            sampleNote(id = 2L, title = "Debug crash", type = NoteType.DEBUG),
            sampleNote(id = 3L, title = "Gradle versions", type = NoteType.LEARNING)
        )
        every { repository.getAllNotesStream() } returns flowOf(notes)
        val viewModel = VaultViewModel(repository)

        viewModel.onSearchQueryChange("gradle")
        val searchState = viewModel.uiState.value
        assertEquals(1, searchState.filteredNotes.size)
        assertEquals("Gradle versions", searchState.filteredNotes.first().title)

        viewModel.onSearchQueryChange("")
        viewModel.selectType(NoteType.DEBUG)
        val typeState = viewModel.uiState.value
        assertEquals(1, typeState.filteredNotes.size)
        assertEquals(NoteType.DEBUG, typeState.filteredNotes.first().type)
    }

    @Test
    fun `repository error emits error message`() = runTest(testDispatcher) {
        every { repository.getAllNotesStream() } returns MutableStateFlow(emptyList())
        val viewModel = VaultViewModel(repository)
        coEvery { repository.createNote(any()) } throws RuntimeException("DB locked")

        viewModel.saveNote(
            title = "Title",
            content = "Content",
            type = NoteType.GENERAL,
            tags = emptyList()
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("DB locked"))
    }

    private fun sampleNote(
        id: Long = 0L,
        title: String = "Sample",
        type: NoteType = NoteType.GENERAL
    ) = Note(
        id = id,
        title = title,
        content = "Sample note content.",
        type = type,
        tags = emptyList()
    )
}
