package com.vibecoding.android.domain.usecase

import com.vibecoding.android.data.ai.router.RequestType
import com.vibecoding.android.data.ai.router.RouterRequest
import com.vibecoding.android.data.ai.router.RouterResponse
import com.vibecoding.android.data.ai.router.Tier
import com.vibecoding.android.data.ai.router.VibeAiRouter
import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.Note
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.SessionReview
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.AiPromptRepository
import com.vibecoding.android.domain.repository.BlockerRepository
import com.vibecoding.android.domain.repository.GoalRepository
import com.vibecoding.android.domain.repository.NoteRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class GenerateSessionReviewUseCaseTest {

    private val blockerRepository: BlockerRepository = mockk(relaxed = true)
    private val noteRepository: NoteRepository = mockk(relaxed = true)
    private val promptRepository: AiPromptRepository = mockk(relaxed = true)
    private val goalRepository: GoalRepository = mockk(relaxed = true)
    private val vibeAiRouter: VibeAiRouter = mockk()

    private val useCase = GenerateSessionReviewUseCase(
        blockerRepository = blockerRepository,
        noteRepository = noteRepository,
        promptRepository = promptRepository,
        goalRepository = goalRepository,
        vibeAiRouter = vibeAiRouter
    )

    @Test
    fun `successful AI review parses summary and next task`() = runTest {
        val session = sampleSession()
        coEvery { blockerRepository.getBlockersBySessionStream(session.id) } returns flowOf(emptyList())
        every { noteRepository.getAllNotesStream() } returns flowOf(emptyList())
        every { promptRepository.getTopRatedPromptsStream(3) } returns flowOf(emptyList())
        every { goalRepository.getActiveGoalsStream() } returns flowOf(emptyList())

        val requestSlot = slot<RouterRequest>()
        coEvery { vibeAiRouter.route(capture(requestSlot)) } returns Result.success(
            RouterResponse(
                tierUsed = Tier.NANO,
                resultText = "SUMMARY: Great Deep Work session.\nNEXT_TASK: Tackle the next feature branch.",
                latencyMs = 0L
            )
        )

        val review = useCase(session)

        assertEquals("Great Deep Work session.", review.summary)
        assertEquals("Tackle the next feature branch.", review.nextTaskSuggestion)
        assertEquals(Tier.NANO, review.tierUsed)
        assertEquals(RequestType.SESSION_REVIEW, requestSlot.captured.type)
    }

    @Test
    fun `AI failure falls back to deterministic review`() = runTest {
        val session = sampleSession(completedTasks = 2)
        val blocker = Blocker(
            sessionId = session.id,
            category = BlockerCategory.BUILD_ERROR,
            description = "Gradle sync failed",
            timeLostMinutes = 10
        )
        coEvery { blockerRepository.getBlockersBySessionStream(session.id) } returns flowOf(listOf(blocker))
        every { noteRepository.getAllNotesStream() } returns flowOf(emptyList())
        every { promptRepository.getTopRatedPromptsStream(3) } returns flowOf(emptyList())
        every { goalRepository.getActiveGoalsStream() } returns flowOf(emptyList())
        coEvery { vibeAiRouter.route(any()) } returns Result.failure(RuntimeException("Nano unavailable"))

        val review = useCase(session)

        assertTrue(review.summary.contains("Deep Work"))
        assertTrue(review.nextTaskSuggestion.isNotBlank())
        assertEquals(Tier.LOCAL, review.tierUsed)
    }

    @Test
    fun `fallback incorporates top blocker when available`() = runTest {
        val session = sampleSession(completedTasks = 1)
        val blocker = Blocker(
            sessionId = session.id,
            category = BlockerCategory.AI_MISUNDERSTANDING,
            description = "",
            timeLostMinutes = 5
        )
        coEvery { blockerRepository.getBlockersBySessionStream(session.id) } returns flowOf(listOf(blocker))
        every { noteRepository.getAllNotesStream() } returns flowOf(emptyList())
        every { promptRepository.getTopRatedPromptsStream(3) } returns flowOf(emptyList())
        every { goalRepository.getActiveGoalsStream() } returns flowOf(emptyList())
        coEvery { vibeAiRouter.route(any()) } returns Result.failure(RuntimeException("Offline"))

        val review = useCase(session)

        assertTrue(review.nextTaskSuggestion.contains("AI Misunderstanding", ignoreCase = true))
    }

    @Test
    fun `fallback suggests top prompt when no blockers`() = runTest {
        val session = sampleSession()
        val prompt = AiPrompt(title = "Refactor helper", promptText = "", strategy = PromptStrategy.REFACTORING, rating = 5)
        coEvery { blockerRepository.getBlockersBySessionStream(session.id) } returns flowOf(emptyList())
        every { noteRepository.getAllNotesStream() } returns flowOf(emptyList())
        every { promptRepository.getTopRatedPromptsStream(3) } returns flowOf(listOf(prompt))
        every { goalRepository.getActiveGoalsStream() } returns flowOf(emptyList())
        coEvery { vibeAiRouter.route(any()) } returns Result.failure(RuntimeException("Offline"))

        val review = useCase(session)

        assertTrue(review.nextTaskSuggestion.contains("Refactor helper"))
    }

    @Test
    fun `AI response without markers uses first line as summary`() = runTest {
        val session = sampleSession()
        coEvery { blockerRepository.getBlockersBySessionStream(session.id) } returns flowOf(emptyList())
        every { noteRepository.getAllNotesStream() } returns flowOf(emptyList())
        every { promptRepository.getTopRatedPromptsStream(3) } returns flowOf(emptyList())
        every { goalRepository.getActiveGoalsStream() } returns flowOf(emptyList())
        coEvery { vibeAiRouter.route(any()) } returns Result.success(
            RouterResponse(
                tierUsed = Tier.CLOUD,
                resultText = "You crushed it today.",
                latencyMs = 0L
            )
        )

        val review = useCase(session)

        assertEquals("You crushed it today.", review.summary)
        assertTrue(review.nextTaskSuggestion.isNotBlank())
    }

    private fun sampleSession(completedTasks: Int = 0) = Session(
        id = 1L,
        vibeType = VibeType.DEEP_WORK,
        startedAt = Instant.now().minusSeconds(1800),
        endedAt = Instant.now(),
        postSessionMood = Mood.FOCUSED,
        taskCompletionCount = completedTasks,
        productivityScore = null
    )
}
