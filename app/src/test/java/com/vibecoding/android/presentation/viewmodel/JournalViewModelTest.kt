package com.vibecoding.android.presentation.viewmodel

import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.repository.AiPromptRepository
import com.vibecoding.android.domain.usecase.PromptRecommendations
import com.vibecoding.android.domain.usecase.PromptRecommendationsUseCase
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
class JournalViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val repository: AiPromptRepository = mockk(relaxed = true)
    private val recommendationsUseCase: PromptRecommendationsUseCase = mockk(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { repository.getAllPromptsStream() } returns flowOf(emptyList())
        every { recommendationsUseCase.recommendations(any()) } returns flowOf(
            PromptRecommendations(emptyList(), emptyList(), emptyList(), null)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is empty and not loading`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)

        val state = viewModel.uiState.first()
        assertEquals(emptyList<AiPrompt>(), state.prompts)
        assertEquals("", state.searchQuery)
        assertFalse(state.showFavoritesOnly)
        assertNull(state.selectedStrategy)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertFalse(state.isAddEditDialogVisible)
        assertNull(state.promptToEdit)
    }

    @Test
    fun `search query change updates state`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)

        viewModel.onSearchQueryChange("compose")

        val state = viewModel.uiState.value
        assertEquals("compose", state.searchQuery)
    }

    @Test
    fun `toggle favorites filter updates state`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)

        viewModel.toggleFavoritesFilter()

        assertTrue(viewModel.uiState.value.showFavoritesOnly)

        viewModel.toggleFavoritesFilter()

        assertFalse(viewModel.uiState.value.showFavoritesOnly)
    }

    @Test
    fun `select strategy updates state`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)

        viewModel.selectStrategy(PromptStrategy.DEBUG)

        assertEquals(PromptStrategy.DEBUG, viewModel.uiState.value.selectedStrategy)

        viewModel.selectStrategy(PromptStrategy.DEBUG)

        assertNull(viewModel.uiState.value.selectedStrategy)
    }

    @Test
    fun `show add dialog reveals empty dialog state`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)

        viewModel.showAddDialog()

        val state = viewModel.uiState.value
        assertTrue(state.isAddEditDialogVisible)
        assertNull(state.promptToEdit)
    }

    @Test
    fun `show edit dialog reveals prompt to edit`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)
        val prompt = samplePrompt(id = 7L)

        viewModel.showEditDialog(prompt)

        val state = viewModel.uiState.value
        assertTrue(state.isAddEditDialogVisible)
        assertEquals(prompt, state.promptToEdit)
    }

    @Test
    fun `dismiss dialog hides dialog state`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)
        viewModel.showAddDialog()

        viewModel.dismissDialog()

        val state = viewModel.uiState.value
        assertFalse(state.isAddEditDialogVisible)
        assertNull(state.promptToEdit)
    }

    @Test
    fun `save new prompt calls repository create`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)
        coEvery { repository.createPrompt(any()) } returns 42L

        viewModel.savePrompt(
            title = "Fix Gradle",
            promptText = "Refactor build.gradle to use version catalogs.",
            strategy = PromptStrategy.REFACTORING,
            tags = listOf("gradle", "build"),
            isFavorite = true
        )
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.createPrompt(
                match {
                    it.title == "Fix Gradle" &&
                        it.promptText == "Refactor build.gradle to use version catalogs." &&
                        it.strategy == PromptStrategy.REFACTORING &&
                        it.tags == listOf("gradle", "build") &&
                        it.isFavorite &&
                        it.id == 0L
                }
            )
        }
    }

    @Test
    fun `save existing prompt calls repository update`() = runTest(testDispatcher) {
        val existing = samplePrompt(id = 3L, title = "Old")
        val viewModel = JournalViewModel(repository, recommendationsUseCase)
        viewModel.showEditDialog(existing)
        coEvery { repository.updatePrompt(any()) } just Runs

        viewModel.savePrompt(
            title = "Updated",
            promptText = "Updated text.",
            strategy = PromptStrategy.EXPLAIN,
            tags = emptyList(),
            isFavorite = false
        )
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.updatePrompt(
                match {
                    it.id == 3L &&
                        it.title == "Updated" &&
                        it.promptText == "Updated text." &&
                        it.strategy == PromptStrategy.EXPLAIN &&
                        it.tags.isEmpty() &&
                        !it.isFavorite
                }
            )
        }
    }

    @Test
    fun `delete prompt calls repository delete`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)
        val prompt = samplePrompt(id = 5L)
        coEvery { repository.deletePrompt(any()) } just Runs

        viewModel.deletePrompt(prompt)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.deletePrompt(prompt) }
    }

    @Test
    fun `toggle favorite flips flag and updates repository`() = runTest(testDispatcher) {
        val viewModel = JournalViewModel(repository, recommendationsUseCase)
        val prompt = samplePrompt(id = 2L, isFavorite = false)
        coEvery { repository.updatePrompt(any()) } just Runs

        viewModel.toggleFavorite(prompt)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.updatePrompt(match { it.id == 2L && it.isFavorite })
        }
    }

    @Test
    fun `filtered prompts apply search and favorites and strategy`() = runTest(testDispatcher) {
        val prompts = listOf(
            samplePrompt(id = 1L, title = "Compose lazy list", strategy = PromptStrategy.GENERATE, isFavorite = true),
            samplePrompt(id = 2L, title = "Debug crash", strategy = PromptStrategy.DEBUG, isFavorite = false),
            samplePrompt(id = 3L, title = "Gradle versions", strategy = PromptStrategy.REFACTORING, isFavorite = true)
        )
        every { repository.getAllPromptsStream() } returns flowOf(prompts)
        val viewModel = JournalViewModel(repository, recommendationsUseCase)

        viewModel.onSearchQueryChange("gradle")
        val searchState = viewModel.uiState.value
        assertEquals(1, searchState.filteredPrompts.size)
        assertEquals("Gradle versions", searchState.filteredPrompts.first().title)

        viewModel.onSearchQueryChange("")
        viewModel.toggleFavoritesFilter()
        val favoriteState = viewModel.uiState.value
        assertEquals(2, favoriteState.filteredPrompts.size)
        assertTrue(favoriteState.filteredPrompts.all { it.isFavorite })

        viewModel.toggleFavoritesFilter()
        viewModel.selectStrategy(PromptStrategy.DEBUG)
        val strategyState = viewModel.uiState.value
        assertEquals(1, strategyState.filteredPrompts.size)
        assertEquals(PromptStrategy.DEBUG, strategyState.filteredPrompts.first().strategy)
    }

    @Test
    fun `search filters prompts by body text`() = runTest(testDispatcher) {
        val prompts = listOf(
            samplePrompt(id = 1L, title = "Compose lazy list", promptText = "Generate a lazy column"),
            samplePrompt(id = 2L, title = "Debug crash", promptText = "Find the null pointer")
        )
        every { repository.getAllPromptsStream() } returns flowOf(prompts)
        val viewModel = JournalViewModel(repository, recommendationsUseCase)

        viewModel.onSearchQueryChange("null pointer")

        val state = viewModel.uiState.value
        assertEquals(1, state.filteredPrompts.size)
        assertEquals("Debug crash", state.filteredPrompts.first().title)
    }

    @Test
    fun `delete prompt removes from list`() = runTest(testDispatcher) {
        val prompts = MutableStateFlow(
            listOf(
                samplePrompt(id = 1L, title = "Keep me"),
                samplePrompt(id = 2L, title = "Delete me")
            )
        )
        every { repository.getAllPromptsStream() } returns prompts
        coEvery { repository.deletePrompt(any()) } just Runs
        val viewModel = JournalViewModel(repository, recommendationsUseCase)

        val toDelete = viewModel.uiState.value.prompts.first { it.title == "Delete me" }
        viewModel.deletePrompt(toDelete)
        prompts.value = prompts.value.filter { it.id != toDelete.id }
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.prompts.none { it.title == "Delete me" })
        coVerify(exactly = 1) { repository.deletePrompt(toDelete) }
    }

    @Test
    fun `repository error emits error message`() = runTest(testDispatcher) {
        every { repository.getAllPromptsStream() } returns MutableStateFlow(emptyList())
        val viewModel = JournalViewModel(repository, recommendationsUseCase)
        coEvery { repository.createPrompt(any()) } throws RuntimeException("DB locked")

        viewModel.savePrompt(
            title = "Title",
            promptText = "Text",
            strategy = PromptStrategy.CUSTOM,
            tags = emptyList(),
            isFavorite = false
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("DB locked"))
    }

    private fun samplePrompt(
        id: Long = 0L,
        title: String = "Sample",
        promptText: String = "Sample prompt text.",
        strategy: PromptStrategy = PromptStrategy.CUSTOM,
        isFavorite: Boolean = false
    ) = AiPrompt(
        id = id,
        title = title,
        promptText = promptText,
        strategy = strategy,
        isFavorite = isFavorite,
        tags = emptyList()
    )
}
