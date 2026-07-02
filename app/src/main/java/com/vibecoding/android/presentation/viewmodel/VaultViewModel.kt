package com.vibecoding.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecoding.android.domain.model.Note
import com.vibecoding.android.domain.model.NoteType
import com.vibecoding.android.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the personal knowledge vault screen.
 */
data class VaultUiState(
    val notes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val selectedType: NoteType? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val noteToEdit: Note? = null,
    val isAddEditDialogVisible: Boolean = false
) {
    val filteredNotes: List<Note>
        get() = notes.filter { note ->
            val matchesQuery = searchQuery.isBlank() ||
                note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true) ||
                note.tags.any { it.contains(searchQuery, ignoreCase = true) }

            val matchesType = selectedType == null || note.type == selectedType

            matchesQuery && matchesType
        }
}

@HiltViewModel
class VaultViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VaultUiState(isLoading = true))
    val uiState: StateFlow<VaultUiState> = _uiState.asStateFlow()

    init {
        noteRepository.getAllNotesStream()
            .onEach { notes ->
                _uiState.update { it.copy(notes = notes, isLoading = false, errorMessage = null) }
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectType(type: NoteType?) {
        _uiState.update {
            it.copy(selectedType = if (it.selectedType == type) null else type)
        }
    }

    fun showAddDialog() {
        _uiState.update { it.copy(isAddEditDialogVisible = true, noteToEdit = null) }
    }

    fun showEditDialog(note: Note) {
        _uiState.update { it.copy(isAddEditDialogVisible = true, noteToEdit = note) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(isAddEditDialogVisible = false, noteToEdit = null) }
    }

    fun saveNote(
        title: String,
        content: String,
        type: NoteType,
        tags: List<String>
    ) {
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()

        if (trimmedTitle.isEmpty() || trimmedContent.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Title and content are required.") }
            return
        }

        viewModelScope.launch {
            runCatching {
                val existing = _uiState.value.noteToEdit
                val cleanedTags = tags.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
                if (existing != null) {
                    noteRepository.updateNote(
                        existing.copy(
                            title = trimmedTitle,
                            content = trimmedContent,
                            type = type,
                            tags = cleanedTags,
                            updatedAt = java.time.Instant.now()
                        )
                    )
                } else {
                    noteRepository.createNote(
                        Note(
                            title = trimmedTitle,
                            content = trimmedContent,
                            type = type,
                            tags = cleanedTags
                        )
                    )
                }
                dismissDialog()
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to save note.") }
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            runCatching {
                noteRepository.deleteNote(note)
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to delete note.") }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
