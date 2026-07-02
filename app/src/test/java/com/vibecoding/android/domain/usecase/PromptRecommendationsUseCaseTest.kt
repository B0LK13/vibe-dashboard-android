package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.repository.AiPromptRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptRecommendationsUseCaseTest {

    private val repository: AiPromptRepository = mockk()
    private val useCase = PromptRecommendationsUseCase(repository)

    @Test
    fun `recommendations empty when no prompts`() = runTest {
        every { repository.getTopRatedPromptsStream(5) } returns flowOf(emptyList())
        every { repository.getMostUsedPromptsStream(5) } returns flowOf(emptyList())

        val result = useCase.recommendations().first()

        assertTrue(result.topRated.isEmpty())
        assertTrue(result.mostUsed.isEmpty())
        assertTrue(result.recommendedForYou.isEmpty())
    }

    @Test
    fun `top rated prompts are returned first`() = runTest {
        val prompts = listOf(
            samplePrompt(id = 1L, rating = 5, usesCount = 1),
            samplePrompt(id = 2L, rating = 4, usesCount = 5),
            samplePrompt(id = 3L, rating = 3, usesCount = 10)
        )
        every { repository.getTopRatedPromptsStream(5) } returns flowOf(prompts)
        every { repository.getMostUsedPromptsStream(5) } returns flowOf(emptyList())

        val result = useCase.recommendations(limit = 5).first()

        assertEquals(3, result.topRated.size)
        assertEquals(1L, result.topRated[0].id)
    }

    @Test
    fun `recommended for you blends score and strategy diversity`() = runTest {
        val prompts = listOf(
            samplePrompt(id = 1L, strategy = PromptStrategy.DEBUG, rating = 5, usesCount = 2),
            samplePrompt(id = 2L, strategy = PromptStrategy.REFACTORING, rating = 4, usesCount = 5),
            samplePrompt(id = 3L, strategy = PromptStrategy.GENERATE, rating = 2, usesCount = 1)
        )
        every { repository.getTopRatedPromptsStream(5) } returns flowOf(prompts)
        every { repository.getMostUsedPromptsStream(5) } returns flowOf(emptyList())

        val result = useCase.recommendations(limit = 5).first()

        assertTrue(result.recommendedForYou.isNotEmpty())
        assertEquals(1L, result.recommendedForYou[0].id)
    }

    @Test
    fun `low scoring prompts are not recommended`() = runTest {
        val prompts = listOf(
            samplePrompt(id = 1L, rating = 0, usesCount = 0),
            samplePrompt(id = 2L, rating = 1, usesCount = 0)
        )
        every { repository.getTopRatedPromptsStream(5) } returns flowOf(prompts)
        every { repository.getMostUsedPromptsStream(5) } returns flowOf(emptyList())

        val result = useCase.recommendations(limit = 5).first()

        assertTrue(result.recommendedForYou.none { it.id == 1L })
    }

    private fun samplePrompt(
        id: Long,
        strategy: PromptStrategy = PromptStrategy.CUSTOM,
        rating: Int = 0,
        usesCount: Int = 0
    ) = AiPrompt(
        id = id,
        title = "Prompt $id",
        promptText = "Text $id",
        strategy = strategy,
        rating = rating,
        usesCount = usesCount
    )
}
