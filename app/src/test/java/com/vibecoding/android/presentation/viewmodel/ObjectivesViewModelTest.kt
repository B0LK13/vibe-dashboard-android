package com.vibecoding.android.presentation.viewmodel

import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectivePriority
import com.vibecoding.android.domain.model.ObjectiveStatus
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.repository.ObjectiveRepository
import com.vibecoding.android.domain.repository.ProjectRepository
import com.vibecoding.android.domain.usecase.DeleteObjectiveUseCase
import com.vibecoding.android.domain.usecase.SaveObjectiveUseCase
import com.vibecoding.android.domain.usecase.UpdateObjectiveStatusUseCase
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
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
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ObjectivesViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val objectiveRepository: ObjectiveRepository = mockk(relaxed = true)
    private val projectRepository: ProjectRepository = mockk(relaxed = true)
    private val saveObjectiveUseCase: SaveObjectiveUseCase = mockk(relaxed = true)
    private val deleteObjectiveUseCase: DeleteObjectiveUseCase = mockk(relaxed = true)
    private val updateObjectiveStatusUseCase: UpdateObjectiveStatusUseCase = mockk(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { objectiveRepository.getAllObjectivesStream() } returns flowOf(emptyList())
        every { projectRepository.getAllProjectsStream() } returns flowOf(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): ObjectivesViewModel {
        return ObjectivesViewModel(
            objectiveRepository = objectiveRepository,
            projectRepository = projectRepository,
            saveObjectiveUseCase = saveObjectiveUseCase,
            deleteObjectiveUseCase = deleteObjectiveUseCase,
            updateObjectiveStatusUseCase = updateObjectiveStatusUseCase
        )
    }

    @Test
    fun `initial state is empty and not loading`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        val state = viewModel.uiState.first()
        assertEquals(emptyList<Objective>(), state.objectives)
        assertEquals(emptyList<Project>(), state.projects)
        assertEquals("", state.searchQuery)
        assertNull(state.selectedStatus)
        assertNull(state.selectedProjectId)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertFalse(state.isAddEditDialogVisible)
        assertNull(state.objectiveToEdit)
    }

    @Test
    fun `load objectives populates state`() = runTest(testDispatcher) {
        val objectives = listOf(
            sampleObjective(id = 1L, title = "Alpha"),
            sampleObjective(id = 2L, title = "Beta")
        )
        every { objectiveRepository.getAllObjectivesStream() } returns flowOf(objectives)

        val viewModel = createViewModel()

        assertEquals(2, viewModel.uiState.value.objectives.size)
        assertEquals("Alpha", viewModel.uiState.value.objectives[0].title)
    }

    @Test
    fun `filter by status updates filtered objectives`() = runTest(testDispatcher) {
        val objectives = listOf(
            sampleObjective(id = 1L, status = ObjectiveStatus.DONE),
            sampleObjective(id = 2L, status = ObjectiveStatus.IN_PROGRESS)
        )
        every { objectiveRepository.getAllObjectivesStream() } returns flowOf(objectives)
        val viewModel = createViewModel()

        viewModel.selectStatus(ObjectiveStatus.DONE)

        val state = viewModel.uiState.value
        assertEquals(ObjectiveStatus.DONE, state.selectedStatus)
        assertEquals(1, state.filteredObjectives.size)
        assertEquals(ObjectiveStatus.DONE, state.filteredObjectives.first().status)
    }

    @Test
    fun `filter by project switches repository stream`() = runTest(testDispatcher) {
        every { objectiveRepository.getAllObjectivesStream() } returns flowOf(emptyList())
        every { objectiveRepository.getObjectivesByProjectStream(5L) } returns flowOf(
            listOf(sampleObjective(id = 1L, projectId = 5L))
        )
        val viewModel = createViewModel()

        viewModel.selectProject(5L)
        advanceUntilIdle()

        assertEquals(5L, viewModel.uiState.value.selectedProjectId)
        assertEquals(1, viewModel.uiState.value.objectives.size)
        assertEquals(5L, viewModel.uiState.value.objectives.first().projectId)
    }

    @Test
    fun `save validation fails when title is blank`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        coEvery { saveObjectiveUseCase.invoke(any()) } returns Result.failure(
            IllegalArgumentException("Title is required.")
        )

        viewModel.saveObjective(
            title = "",
            description = "Description",
            priority = ObjectivePriority.MEDIUM,
            targetDateMs = null
        )
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `save new objective calls use case`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        coEvery { saveObjectiveUseCase.invoke(any()) } returns Result.success(42L)

        viewModel.saveObjective(
            title = "New Feature",
            description = "Build it",
            priority = ObjectivePriority.HIGH,
            targetDateMs = null
        )
        advanceUntilIdle()

        coVerify(exactly = 1) {
            saveObjectiveUseCase.invoke(
                match {
                    it.title == "New Feature" &&
                        it.description == "Build it" &&
                        it.priority == ObjectivePriority.HIGH &&
                        it.status == ObjectiveStatus.NOT_STARTED
                }
            )
        }
        assertFalse(viewModel.uiState.value.isAddEditDialogVisible)
    }

    @Test
    fun `update status calls use case`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        val objective = sampleObjective(id = 3L, status = ObjectiveStatus.NOT_STARTED)
        coEvery { updateObjectiveStatusUseCase.invoke(any(), any()) } returns Result.success(Unit)

        viewModel.updateStatus(objective, ObjectiveStatus.IN_PROGRESS)
        advanceUntilIdle()

        coVerify(exactly = 1) { updateObjectiveStatusUseCase.invoke(objective, ObjectiveStatus.IN_PROGRESS) }
    }

    @Test
    fun `delete objective calls use case`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        val objective = sampleObjective(id = 5L)
        coEvery { deleteObjectiveUseCase.invoke(any()) } returns Result.success(Unit)

        viewModel.deleteObjective(objective)
        advanceUntilIdle()

        coVerify(exactly = 1) { deleteObjectiveUseCase.invoke(objective) }
    }

    @Test
    fun `search filters objectives locally`() = runTest(testDispatcher) {
        val objectives = listOf(
            sampleObjective(id = 1L, title = "Compose UI"),
            sampleObjective(id = 2L, title = "Room migration")
        )
        every { objectiveRepository.getAllObjectivesStream() } returns flowOf(objectives)
        val viewModel = createViewModel()

        viewModel.onSearchQueryChange("room")

        assertEquals(1, viewModel.uiState.value.filteredObjectives.size)
        assertEquals("Room migration", viewModel.uiState.value.filteredObjectives.first().title)
    }

    @Test
    fun `repository error emits error message`() = runTest(testDispatcher) {
        every { objectiveRepository.getAllObjectivesStream() } returns MutableStateFlow(emptyList())
        val viewModel = createViewModel()
        coEvery { saveObjectiveUseCase.invoke(any()) } returns Result.failure(RuntimeException("DB locked"))

        viewModel.saveObjective(
            title = "Title",
            description = "Description",
            priority = ObjectivePriority.LOW,
            targetDateMs = null
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("DB locked"))
    }

    @Test
    fun `dialog state toggles correctly`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.showAddDialog()
        assertTrue(viewModel.uiState.value.isAddEditDialogVisible)
        assertNull(viewModel.uiState.value.objectiveToEdit)

        val objective = sampleObjective(id = 7L)
        viewModel.showEditDialog(objective)
        assertTrue(viewModel.uiState.value.isAddEditDialogVisible)
        assertEquals(objective, viewModel.uiState.value.objectiveToEdit)

        viewModel.dismissDialog()
        assertFalse(viewModel.uiState.value.isAddEditDialogVisible)
        assertNull(viewModel.uiState.value.objectiveToEdit)
    }

    private fun sampleObjective(
        id: Long = 0L,
        title: String = "Sample",
        projectId: Long = 1L,
        status: ObjectiveStatus = ObjectiveStatus.NOT_STARTED
    ) = Objective(
        id = id,
        projectId = projectId,
        title = title,
        description = "Sample objective description.",
        status = status,
        priority = ObjectivePriority.MEDIUM,
        updatedAt = Instant.EPOCH
    )
}
