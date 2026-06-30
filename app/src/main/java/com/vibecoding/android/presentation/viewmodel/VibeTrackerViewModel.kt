package com.vibecoding.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.SessionRepository
import com.vibecoding.android.domain.usecase.TrackSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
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

@HiltViewModel
class VibeTrackerViewModel @Inject constructor(
    private val trackSessionUseCase: TrackSessionUseCase,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<TrackerUiState>(TrackerUiState.Idle)
    val uiState: StateFlow<TrackerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            restoreActiveSession()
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
                tags = tags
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

        if (current.isPaused) {
            _uiState.update { current.copy(isPaused = false) }
            startTimer(session)
        } else {
            timerJob?.cancel()
            _uiState.update { current.copy(isPaused = true) }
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
        }
    }

    fun reset() {
        timerJob?.cancel()
        _uiState.value = TrackerUiState.Idle
    }

    private fun startTimer(session: Session) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val elapsed = Duration.between(session.startedAt, java.time.Instant.now())
                _uiState.update { state ->
                    (state as? TrackerUiState.Active)?.copy(elapsed = elapsed) ?: state
                }
            }
        }
    }

    private suspend fun restoreActiveSession() {
        val active = sessionRepository.getActiveSession() ?: return
        _uiState.value = TrackerUiState.Active(
            session = active,
            elapsed = Duration.between(active.startedAt, java.time.Instant.now())
        )
        startTimer(active)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
