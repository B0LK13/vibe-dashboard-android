package com.vibecoding.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewModelScope
import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.repository.AiPromptRepository
import com.vibecoding.android.domain.usecase.PromptRecommendations
import com.vibecoding.android.domain.usecase.PromptRecommendationsUseCase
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
 * UI state for the AI Prompt Journal screen.
 */
data class JournalUiState(
    val prompts: List<AiPrompt> = emptyList(),
    val searchQuery: String = "",
    val showFavoritesOnly: Boolean = false,
    val selectedStrategy: PromptStrategy? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val promptToEdit: AiPrompt? = null,
    val isAddEditDialogVisible: Boolean = false,
    val recommendations: PromptRecommendations = PromptRecommendations(
        topRated = emptyList(),
        mostUsed = emptyList(),
        recommendedForYou = emptyList(),
        topStrategy = null
    )
) {
    /**
     * Prompts filtered by the current search query, favorite toggle, and strategy filter.
     */
    val filteredPrompts: List<AiPrompt>
        get() = prompts.filter { prompt ->
            val matchesQuery = searchQuery.isBlank() ||
                prompt.title.contains(searchQuery, ignoreCase = true) ||
                prompt.promptText.contains(searchQuery, ignoreCase = true) ||
                prompt.tags.any { it.contains(searchQuery, ignoreCase = true) }

            val matchesFavorite = !showFavoritesOnly || prompt.isFavorite

            val matchesStrategy = selectedStrategy == null || prompt.strategy == selectedStrategy

            matchesQuery && matchesFavorite && matchesStrategy
        }
}

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val aiPromptRepository: AiPromptRepository,
    private val promptRecommendationsUseCase: PromptRecommendationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(JournalUiState(isLoading = true))
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    init {
        aiPromptRepository.getAllPromptsStream()
            .onEach { prompts ->
                _uiState.update { it.copy(prompts = prompts, isLoading = false, errorMessage = null) }
            }
            .launchIn(viewModelScope)

        promptRecommendationsUseCase.recommendations()
            .onEach { recommendations ->
                _uiState.update { it.copy(recommendations = recommendations) }
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }
    }

    fun selectStrategy(strategy: PromptStrategy?) {
        _uiState.update {
            it.copy(selectedStrategy = if (it.selectedStrategy == strategy) null else strategy)
        }
    }

    fun showAddDialog() {
        _uiState.update { it.copy(isAddEditDialogVisible = true, promptToEdit = null) }
    }

    fun showEditDialog(prompt: AiPrompt) {
        _uiState.update { it.copy(isAddEditDialogVisible = true, promptToEdit = prompt) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(isAddEditDialogVisible = false, promptToEdit = null) }
    }

    fun savePrompt(
        title: String,
        promptText: String,
        strategy: PromptStrategy,
        tags: List<String>,
        isFavorite: Boolean,
        rating: Int = 0
    ) {
        val trimmedTitle = title.trim()
        val trimmedText = promptText.trim()

        if (trimmedTitle.isEmpty() || trimmedText.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Title and prompt text are required.") }
            return
        }

        if (rating !in 0..5) {
            _uiState.update { it.copy(errorMessage = "Rating must be between 0 and 5.") }
            return
        }

        viewModelScope.launch {
            runCatching {
                val existing = _uiState.value.promptToEdit
                val cleanedTags = tags.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
                if (existing != null) {
                    aiPromptRepository.updatePrompt(
                        existing.copy(
                            title = trimmedTitle,
                            promptText = trimmedText,
                            strategy = strategy,
                            tags = cleanedTags,
                            isFavorite = isFavorite,
                            rating = rating
                        )
                    )
                } else {
                    aiPromptRepository.createPrompt(
                        AiPrompt(
                            title = trimmedTitle,
                            promptText = trimmedText,
                            strategy = strategy,
                            tags = cleanedTags,
                            isFavorite = isFavorite,
                            rating = rating
                        )
                    )
                }
                dismissDialog()
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to save prompt.") }
            }
        }
    }

    fun ratePrompt(prompt: AiPrompt, rating: Int) {
        if (rating !in 0..5) {
            _uiState.update { it.copy(errorMessage = "Rating must be between 0 and 5.") }
            return
        }
        viewModelScope.launch {
            runCatching {
                aiPromptRepository.updatePrompt(prompt.copy(rating = rating))
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to rate prompt.") }
            }
        }
    }

    fun copyPrompt(prompt: AiPrompt) {
        viewModelScope.launch {
            runCatching {
                aiPromptRepository.incrementUsesCount(prompt.id)
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to copy prompt.") }
            }
        }
    }

    fun deletePrompt(prompt: AiPrompt) {
        viewModelScope.launch {
            runCatching {
                aiPromptRepository.deletePrompt(prompt)
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to delete prompt.") }
            }
        }
    }

    fun toggleFavorite(prompt: AiPrompt) {
        viewModelScope.launch {
            runCatching {
                aiPromptRepository.updatePrompt(prompt.copy(isFavorite = !prompt.isFavorite))
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to update favorite.") }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
