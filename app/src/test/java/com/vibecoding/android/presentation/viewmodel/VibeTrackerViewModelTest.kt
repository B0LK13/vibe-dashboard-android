package com.vibecoding.android.presentation.viewmodel

import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.model.ProjectStatus
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.SessionReview
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.BlockerRepository
import com.vibecoding.android.domain.repository.BuildEventRepository
import com.vibecoding.android.domain.repository.ProjectRepository
import com.vibecoding.android.domain.repository.SessionRepository
import com.vibecoding.android.domain.usecase.GenerateSessionReviewUseCase
import com.vibecoding.android.domain.usecase.TrackSessionUseCase
import com.vibecoding.android.domain.util.MonotonicClock
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
class VibeTrackerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var trackSessionUseCase: TrackSessionUseCase
    private val sessionRepository: SessionRepository = mockk(relaxed = true)
    private val blockerRepository: BlockerRepository = mockk(relaxed = true)
    private val buildEventRepository: BuildEventRepository = mockk(relaxed = true)
    private val generateSessionReviewUseCase: GenerateSessionReviewUseCase = mockk(relaxed = true)
    private val fakeProjectRepository = FakeProjectRepository()
    private val fakeMonotonicClock = FakeMonotonicClock()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        coEvery { sessionRepository.getActiveSession() } returns null
        trackSessionUseCase = TrackSessionUseCase(sessionRepository, fakeMonotonicClock)
    }

    private fun createViewModel(): VibeTrackerViewModel {
        return VibeTrackerViewModel(
            trackSessionUseCase = trackSessionUseCase,
            sessionRepository = sessionRepository,
            projectRepository = fakeProjectRepository,
            blockerRepository = blockerRepository,
            buildEventRepository = buildEventRepository,
            generateSessionReviewUseCase = generateSessionReviewUseCase,
            monotonicClock = fakeMonotonicClock
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is idle then loads projects`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        assertTrue(viewModel.uiState.value is TrackerUiState.Idle)
        assertTrue(viewModel.projectState.value.isLoading)

        advanceUntilIdle()

        assertFalse(viewModel.projectState.value.isLoading)
    }

    @Test
    fun `projects flow updates project state`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        val projects = listOf(
            sampleProject(id = 1L, name = "Alpha"),
            sampleProject(id = 2L, name = "Beta")
        )

        fakeProjectRepository.emit(projects)
        advanceUntilIdle()

        assertEquals(projects, viewModel.projectState.value.projects)
        assertFalse(viewModel.projectState.value.isLoading)
    }

    @Test
    fun `selectProject updates selected project id`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.selectProject(5L)

        assertEquals(5L, viewModel.projectState.value.selectedProjectId)
    }

    @Test
    fun `selected project is cleared when no longer in active list`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        fakeProjectRepository.emit(listOf(sampleProject(id = 1L, name = "Alpha")))
        advanceUntilIdle()
        viewModel.selectProject(1L)

        fakeProjectRepository.emit(emptyList())
        advanceUntilIdle()

        assertNull(viewModel.projectState.value.selectedProjectId)
    }

    @Test
    fun `createProject inserts project and selects it`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.createProject("My App", "Description", "com.example")
        advanceUntilIdle()

        val projects = viewModel.projectState.value.projects
        assertEquals(1, projects.size)
        assertEquals("My App", projects[0].name)
        assertEquals(1L, viewModel.projectState.value.selectedProjectId)
    }

    @Test
    fun `createProject with blank name emits error`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.createProject("   ")
        advanceUntilIdle()

        assertEquals(0, viewModel.projectState.value.projects.size)
        assertNotNull(viewModel.projectState.value.errorMessage)
    }

    @Test
    fun `startSession uses selected project id`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        fakeProjectRepository.emit(listOf(sampleProject(id = 3L, name = "Gamma")))
        advanceUntilIdle()
        viewModel.selectProject(3L)
        coEvery { sessionRepository.createSession(any()) } returns 10L

        viewModel.startSession(VibeType.DEEP_WORK)
        advanceTimeBy(100)

        assertTrue(viewModel.uiState.value is TrackerUiState.Active)
        coVerify(exactly = 1) {
            sessionRepository.createSession(
                match {
                    it.vibeType == VibeType.DEEP_WORK && it.projectId == 3L
                }
            )
        }
    }

    @Test
    fun `restoreActiveSession sets project id from session`() = runTest(testDispatcher) {
        fakeProjectRepository.emit(listOf(sampleProject(id = 2L, name = "Project Two")))
        val active = Session(
            id = 5L,
            vibeType = VibeType.AI_PROMPTING,
            startedAt = Instant.now().minusSeconds(120),
            projectId = 2L
        )
        coEvery { sessionRepository.getActiveSession() } returns active

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(2L, viewModel.projectState.value.selectedProjectId)
        assertTrue(viewModel.uiState.value is TrackerUiState.Active)
    }

    @Test
    fun `stopSession emits session review and finishes`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        fakeProjectRepository.emit(listOf(sampleProject(id = 1L, name = "Project One")))
        advanceUntilIdle()

        coEvery { sessionRepository.createSession(any()) } returns 10L
        viewModel.startSession(VibeType.DEEP_WORK)
        advanceTimeBy(100)

        val finished = Session(
            id = 10L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = Instant.now().minusSeconds(60),
            endedAt = Instant.now(),
            postSessionMood = Mood.FOCUSED,
            taskCompletionCount = 2
        )
        coEvery { sessionRepository.updateSession(any()) } just Runs
        coEvery { generateSessionReviewUseCase(any()) } returns SessionReview(
            summary = "Good session.",
            nextTaskSuggestion = "Keep going."
        )

        viewModel.stopSession(Mood.FOCUSED, 2)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is TrackerUiState.Finished)
        assertEquals("Good session.", viewModel.pendingReview.value?.summary)
        assertEquals("Keep going.", viewModel.pendingReview.value?.nextTaskSuggestion)
    }

    @Test
    fun `dismissReview clears pending review`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        fakeProjectRepository.emit(listOf(sampleProject(id = 1L, name = "Project One")))
        advanceUntilIdle()

        coEvery { sessionRepository.createSession(any()) } returns 11L
        viewModel.startSession(VibeType.AI_PROMPTING)
        advanceTimeBy(100)

        coEvery { sessionRepository.updateSession(any()) } just Runs
        coEvery { generateSessionReviewUseCase(any()) } returns SessionReview(
            summary = "Done.",
            nextTaskSuggestion = "Next."
        )

        viewModel.stopSession(Mood.FLOW_STATE, 1)
        advanceUntilIdle()

        assertNotNull(viewModel.pendingReview.value)

        viewModel.dismissReview()

        assertNull(viewModel.pendingReview.value)
    }

    @Test
    fun `pauseSession updates isPaused and preserves elapsed time`() = runTest(testDispatcher) {
        coEvery { sessionRepository.createSession(any()) } returns 1L
        coEvery { sessionRepository.updateSession(any()) } just Runs
        val viewModel = createViewModel()
        viewModel.startSession(VibeType.DEEP_WORK)
        advanceUntilIdle()

        val activeBefore = viewModel.uiState.value as TrackerUiState.Active
        assertFalse(activeBefore.isPaused)

        fakeMonotonicClock.now += 5_000L
        viewModel.togglePause()
        advanceUntilIdle()

        val paused = viewModel.uiState.value as TrackerUiState.Active
        assertTrue(paused.isPaused)
        assertTrue(paused.session.elapsedBeforePauseMs >= 5_000L)
    }

    @Test
    fun `resumeSession restores running timer`() = runTest(testDispatcher) {
        coEvery { sessionRepository.createSession(any()) } returns 1L
        coEvery { sessionRepository.updateSession(any()) } just Runs
        val viewModel = createViewModel()
        viewModel.startSession(VibeType.DEEP_WORK)
        advanceUntilIdle()

        fakeMonotonicClock.now += 5_000L
        viewModel.togglePause()
        advanceUntilIdle()

        val paused = viewModel.uiState.value as TrackerUiState.Active
        val elapsedBeforeResume = paused.session.elapsedBeforePauseMs

        fakeMonotonicClock.now += 3_000L
        viewModel.togglePause()
        advanceUntilIdle()

        val resumed = viewModel.uiState.value as TrackerUiState.Active
        assertFalse(resumed.isPaused)
        assertEquals(elapsedBeforeResume, resumed.session.elapsedBeforePauseMs)
        assertEquals(fakeMonotonicClock.now, resumed.session.lastResumeAtMonotonicMs)
    }

    private fun sampleProject(id: Long, name: String) = Project(
        id = id,
        name = name,
        description = "",
        packageName = "",
        status = ProjectStatus.ACTIVE,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )

    private class FakeMonotonicClock : MonotonicClock {
        var now = 1_000_000L

        override fun nowMs(): Long = now
    }

    private class FakeProjectRepository : ProjectRepository {
        private val flow = MutableStateFlow(emptyList<Project>())
        private var nextId = 1L

        fun emit(projects: List<Project>) {
            flow.value = projects
        }

        override suspend fun createProject(project: Project): Long {
            val id = nextId++
            flow.value = flow.value + project.copy(id = id)
            return id
        }

        override suspend fun updateProject(project: Project) {
            flow.value = flow.value.map { if (it.id == project.id) project else it }
        }

        override suspend fun deleteProject(project: Project) {
            flow.value = flow.value.filter { it.id != project.id }
        }

        override suspend fun getProjectById(id: Long): Project? {
            return flow.value.find { it.id == id }
        }

        override fun getAllProjectsStream(): Flow<List<Project>> = flow

        override fun getActiveProjectsStream(): Flow<List<Project>> = flow

        override suspend fun getMostRecentlyActiveProject(): Project? {
            return flow.value.firstOrNull()
        }
    }
}
