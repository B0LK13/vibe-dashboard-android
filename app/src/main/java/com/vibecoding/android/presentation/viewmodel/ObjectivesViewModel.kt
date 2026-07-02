package com.vibecoding.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectivePriority
import com.vibecoding.android.domain.model.ObjectiveStatus
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.repository.ObjectiveRepository
import com.vibecoding.android.domain.repository.ProjectRepository
import com.vibecoding.android.domain.usecase.DeleteObjectiveUseCase
import com.vibecoding.android.domain.usecase.SaveObjectiveUseCase
import com.vibecoding.android.domain.usecase.UpdateObjectiveStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

/**
 * UI state for the objectives tracking screen.
 */
data class ObjectivesUiState(
    val objectives: List<Objective> = emptyList(),
    val projects: List<Project> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: ObjectiveStatus? = null,
    val selectedProjectId: Long? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val objectiveToEdit: Objective? = null,
    val isAddEditDialogVisible: Boolean = false
) {
    val filteredObjectives: List<Objective>
        get() = objectives.filter { objective ->
            val matchesQuery = searchQuery.isBlank() ||
                objective.title.contains(searchQuery, ignoreCase = true) ||
                objective.description.contains(searchQuery, ignoreCase = true)

            val matchesStatus = selectedStatus == null || objective.status == selectedStatus

            matchesQuery && matchesStatus
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ObjectivesViewModel @Inject constructor(
    private val objectiveRepository: ObjectiveRepository,
    private val projectRepository: ProjectRepository,
    private val saveObjectiveUseCase: SaveObjectiveUseCase,
    private val deleteObjectiveUseCase: DeleteObjectiveUseCase,
    private val updateObjectiveStatusUseCase: UpdateObjectiveStatusUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ObjectivesUiState(isLoading = true))
    val uiState: StateFlow<ObjectivesUiState> = _uiState.asStateFlow()

    init {
        _uiState
            .map { it.selectedProjectId }
            .distinctUntilChanged()
            .flatMapLatest { projectId ->
                if (projectId != null) {
                    objectiveRepository.getObjectivesByProjectStream(projectId)
                } else {
                    objectiveRepository.getAllObjectivesStream()
                }
            }
            .onEach { objectives ->
                _uiState.update {
                    it.copy(objectives = objectives, isLoading = false, errorMessage = null)
                }
            }
            .launchIn(viewModelScope)

        projectRepository.getAllProjectsStream()
            .onEach { projects ->
                _uiState.update { it.copy(projects = projects) }
            }
            .launchIn(viewModelScope)
    }

    fun selectProject(projectId: Long?) {
        _uiState.update { it.copy(selectedProjectId = projectId) }
    }

    fun selectStatus(status: ObjectiveStatus?) {
        _uiState.update {
            it.copy(selectedStatus = if (it.selectedStatus == status) null else status)
        }
    }

    fun showAddDialog() {
        _uiState.update {
            it.copy(isAddEditDialogVisible = true, objectiveToEdit = null)
        }
    }

    fun showEditDialog(objective: Objective) {
        _uiState.update {
            it.copy(isAddEditDialogVisible = true, objectiveToEdit = objective)
        }
    }

    fun dismissDialog() {
        _uiState.update {
            it.copy(isAddEditDialogVisible = false, objectiveToEdit = null)
        }
    }

    fun saveObjective(
        title: String,
        description: String,
        priority: ObjectivePriority,
        targetDateMs: Long?,
        status: ObjectiveStatus? = null
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Title is required.") }
            return
        }

        viewModelScope.launch {
            runCatching {
                val existing = _uiState.value.objectiveToEdit
                val targetDate = targetDateMs?.let { Instant.ofEpochMilli(it) }
                val objective = if (existing != null) {
                    existing.copy(
                        title = trimmedTitle,
                        description = description.trim(),
                        status = status ?: existing.status,
                        priority = priority,
                        targetDate = targetDate,
                        updatedAt = Instant.now()
                    )
                } else {
                    val projectId = _uiState.value.selectedProjectId
                        ?: _uiState.value.projects.firstOrNull()?.id
                        ?: 0L
                    Objective(
                        projectId = projectId,
                        title = trimmedTitle,
                        description = description.trim(),
                        status = status ?: ObjectiveStatus.NOT_STARTED,
                        priority = priority,
                        targetDate = targetDate
                    )
                }

                saveObjectiveUseCase(objective)
                    .onSuccess { dismissDialog() }
                    .onFailure { error ->
                        _uiState.update {
                            it.copy(errorMessage = error.message ?: "Failed to save objective.")
                        }
                    }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "Failed to save objective.")
                }
            }
        }
    }

    fun deleteObjective(objective: Objective) {
        viewModelScope.launch {
            deleteObjectiveUseCase(objective)
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Failed to delete objective.")
                    }
                }
        }
    }

    fun updateStatus(objective: Objective, newStatus: ObjectiveStatus) {
        viewModelScope.launch {
            updateObjectiveStatusUseCase(objective, newStatus)
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Failed to update status.")
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
