package com.vibecoding.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.model.BuildEvent
import com.vibecoding.android.domain.model.BuildOutcome
import com.vibecoding.android.domain.model.BuildType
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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

sealed class TrackerUiState {
    data object Idle : TrackerUiState()
    data class Active(
        val session: Session,
        val elapsed: Duration,
        val isPaused: Boolean = false
    ) : TrackerUiState()

    data class Finished(
        val session: Session
    ) : TrackerUiState()
}

data class TrackerProjectState(
    val projects: List<Project> = emptyList(),
    val selectedProjectId: Long? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class VibeTrackerViewModel @Inject constructor(
    private val trackSessionUseCase: TrackSessionUseCase,
    private val sessionRepository: SessionRepository,
    private val projectRepository: ProjectRepository,
    private val blockerRepository: BlockerRepository,
    private val buildEventRepository: BuildEventRepository,
    private val generateSessionReviewUseCase: GenerateSessionReviewUseCase,
    private val monotonicClock: MonotonicClock
) : ViewModel() {

    private val _uiState = MutableStateFlow<TrackerUiState>(TrackerUiState.Idle)
    val uiState: StateFlow<TrackerUiState> = _uiState.asStateFlow()

    private val _projectState = MutableStateFlow(TrackerProjectState())
    val projectState: StateFlow<TrackerProjectState> = _projectState.asStateFlow()

    private val _pendingReview = MutableStateFlow<SessionReview?>(null)
    val pendingReview: StateFlow<SessionReview?> = _pendingReview.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            restoreActiveSession()
        }
        loadProjects()
    }

    fun selectProject(projectId: Long?) {
        _projectState.update { it.copy(selectedProjectId = projectId) }
    }

    fun createProject(name: String, description: String = "", packageName: String = "") {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            _projectState.update { it.copy(errorMessage = "Project name is required.") }
            return
        }

        viewModelScope.launch {
            runCatching {
                val project = Project(
                    name = trimmedName,
                    description = description.trim(),
                    packageName = packageName.trim(),
                    status = ProjectStatus.ACTIVE,
                    createdAt = Instant.now(),
                    updatedAt = Instant.now()
                )
                val id = projectRepository.createProject(project)
                _projectState.update {
                    it.copy(selectedProjectId = id, errorMessage = null)
                }
            }.onFailure { error ->
                _projectState.update {
                    it.copy(errorMessage = error.message ?: "Failed to create project.")
                }
            }
        }
    }

    fun startSession(
        vibeType: VibeType,
        preSessionMood: Mood? = null,
        tags: List<String> = emptyList()
    ) {
        if (_uiState.value is TrackerUiState.Active) return

        viewModelScope.launch {
            val session = trackSessionUseCase.startSession(
                vibeType = vibeType,
                preSessionMood = preSessionMood,
                tags = tags,
                projectId = _projectState.value.selectedProjectId
            )
            _uiState.value = TrackerUiState.Active(
                session = session,
                elapsed = Duration.ZERO
            )
            startTimer(session)
        }
    }

    fun togglePause() {
        val current = _uiState.value as? TrackerUiState.Active ?: return
        val session = current.session
        val now = monotonicClock.nowMs()

        viewModelScope.launch {
            val updatedSession = if (current.isPaused) {
                session.copy(
                    lastResumeAtMonotonicMs = now,
                    isPaused = false
                )
            } else {
                timerJob?.cancel()
                val running = (now - session.lastResumeAtMonotonicMs).coerceAtLeast(0L)
                session.copy(
                    elapsedBeforePauseMs = session.elapsedBeforePauseMs + running,
                    isPaused = true
                )
            }
            sessionRepository.updateSession(updatedSession)
            _uiState.update { current.copy(session = updatedSession, isPaused = updatedSession.isPaused) }
            if (!updatedSession.isPaused) {
                startTimer(updatedSession)
            }
        }
    }

    fun stopSession(postSessionMood: Mood? = null, completedTasks: Int = 0) {
        val current = _uiState.value as? TrackerUiState.Active ?: return
        timerJob?.cancel()

        viewModelScope.launch {
            val finished = trackSessionUseCase.endSession(
                session = current.session,
                postSessionMood = postSessionMood,
                completedTasks = completedTasks
            )
            _uiState.value = TrackerUiState.Finished(finished)
            runCatching {
                _pendingReview.value = generateSessionReviewUseCase(finished)
            }.onFailure { error ->
                _projectState.update {
                    it.copy(errorMessage = error.message ?: "Could not generate session review.")
                }
            }
        }
    }

    fun dismissReview() {
        _pendingReview.value = null
    }

    fun reset() {
        timerJob?.cancel()
        _uiState.value = TrackerUiState.Idle
    }

    fun dismissProjectError() {
        _projectState.update { it.copy(errorMessage = null) }
    }

    fun logBlocker(
        category: BlockerCategory,
        timeLostMinutes: Int,
        description: String = ""
    ) {
        val current = _uiState.value as? TrackerUiState.Active ?: return
        if (timeLostMinutes < 0) {
            _projectState.update { it.copy(errorMessage = "Time lost cannot be negative.") }
            return
        }

        viewModelScope.launch {
            runCatching {
                blockerRepository.createBlocker(
                    Blocker(
                        sessionId = current.session.id,
                        category = category,
                        description = description.trim(),
                        timeLostMinutes = timeLostMinutes
                    )
                )
            }.onFailure { error ->
                _projectState.update {
                    it.copy(errorMessage = error.message ?: "Failed to log blocker.")
                }
            }
        }
    }

    fun logBuildEvent(
        outcome: BuildOutcome,
        type: BuildType = BuildType.BUILD,
        durationMs: Long = 0L,
        notes: String = ""
    ) {
        val projectId = _projectState.value.selectedProjectId
        if (projectId == null) {
            _projectState.update { it.copy(errorMessage = "Select a project before logging a build event.") }
            return
        }

        viewModelScope.launch {
            runCatching {
                buildEventRepository.createBuildEvent(
                    BuildEvent(
                        projectId = projectId,
                        outcome = outcome,
                        type = type,
                        durationMs = durationMs.coerceAtLeast(0L),
                        notes = notes.trim()
                    )
                )
            }.onFailure { error ->
                _projectState.update {
                    it.copy(errorMessage = error.message ?: "Failed to log build event.")
                }
            }
        }
    }

    private fun loadProjects() {
        projectRepository.getActiveProjectsStream()
            .onEach { projects ->
                _projectState.update { state ->
                    val selectedStillValid = state.selectedProjectId?.let { id ->
                        projects.any { it.id == id }
                    } ?: true
                    state.copy(
                        projects = projects,
                        isLoading = false,
                        selectedProjectId = if (selectedStillValid) state.selectedProjectId else null
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun startTimer(session: Session) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    (state as? TrackerUiState.Active)?.copy(elapsed = session.duration) ?: state
                }
            }
        }
    }

    private suspend fun restoreActiveSession() {
        val active = sessionRepository.getActiveSession() ?: return
        _uiState.value = TrackerUiState.Active(
            session = active,
            elapsed = active.duration,
            isPaused = active.isPaused
        )
        active.projectId?.let { projectId ->
            _projectState.update { it.copy(selectedProjectId = projectId) }
        }
        if (!active.isPaused) {
            startTimer(active)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
