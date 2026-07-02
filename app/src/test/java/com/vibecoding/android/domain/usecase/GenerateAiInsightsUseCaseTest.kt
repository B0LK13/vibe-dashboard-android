package com.vibecoding.android.domain.usecase

import com.vibecoding.android.data.ai.router.RequestType
import com.vibecoding.android.data.ai.router.RouterRequest
import com.vibecoding.android.data.ai.router.RouterResponse
import com.vibecoding.android.data.ai.router.Tier
import com.vibecoding.android.data.ai.router.VibeAiRouter
import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalPeriod
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.InsightType
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.BlockerRepository
import com.vibecoding.android.domain.repository.GoalRepository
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
import java.time.Duration
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class GenerateAiInsightsUseCaseTest {

    private val vibeAiRouter: VibeAiRouter = mockk()
    private val fallback: GenerateInsightsUseCase = GenerateInsightsUseCase()
    private val blockerRepository: BlockerRepository = mockk(relaxed = true)
    private val goalRepository: GoalRepository = mockk(relaxed = true)

    private val useCase = GenerateAiInsightsUseCase(
        vibeAiRouter = vibeAiRouter,
        fallback = fallback,
        blockerRepository = blockerRepository,
        goalRepository = goalRepository
    )

    @Test
    fun `empty sessions return no insights`() = runTest {
        val result = useCase(emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `successful AI response parses insights`() = runTest {
        val sessions = sampleSessions()
        coEvery { blockerRepository.getRecentBlockers(10) } returns emptyList()
        every { goalRepository.getActiveGoalsStream() } returns flowOf(emptyList())

        val requestSlot = slot<RouterRequest>()
        coEvery { vibeAiRouter.route(capture(requestSlot)) } returns Result.success(
            RouterResponse(
                tierUsed = Tier.NANO,
                resultText = """
                    TITLE: Power Vibe
                    DESCRIPTION: Deep Work sessions score 15% higher for you.
                    TYPE: VIBE

                    TITLE: Build Error Pattern
                    DESCRIPTION: Build errors cost you 20 minutes this week.
                    TYPE: PRODUCTIVITY
                """.trimIndent(),
                latencyMs = 0L
            )
        )

        val result = useCase(sessions)

        assertEquals(2, result.size)
        assertEquals("Power Vibe", result[0].title)
        assertEquals(InsightType.VIBE, result[0].type)
        assertEquals(RequestType.INSIGHT, requestSlot.captured.type)
    }

    @Test
    fun `AI failure falls back to heuristic insights`() = runTest {
        val sessions = sampleSessions()
        coEvery { blockerRepository.getRecentBlockers(10) } returns emptyList()
        every { goalRepository.getActiveGoalsStream() } returns flowOf(emptyList())
        coEvery { vibeAiRouter.route(any()) } returns Result.failure(RuntimeException("Offline"))

        val result = useCase(sessions)

        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.title.isNotBlank() && it.description.isNotBlank() })
    }

    @Test
    fun `unparseable AI response falls back to heuristic insights`() = runTest {
        val sessions = sampleSessions()
        coEvery { blockerRepository.getRecentBlockers(10) } returns emptyList()
        every { goalRepository.getActiveGoalsStream() } returns flowOf(emptyList())
        coEvery { vibeAiRouter.route(any()) } returns Result.success(
            RouterResponse(
                tierUsed = Tier.CLOUD,
                resultText = "Just some unstructured thoughts.",
                latencyMs = 0L
            )
        )

        val result = useCase(sessions)

        assertTrue(result.isNotEmpty())
    }

    private fun sampleSessions(): List<Session> {
        val base = Instant.now().minusSeconds(86_400)
        return listOf(
            Session(
                id = 1L,
                vibeType = VibeType.DEEP_WORK,
                startedAt = base,
                endedAt = base.plusSeconds(3600),
                postSessionMood = Mood.FOCUSED,
                productivityScore = ProductivityScore(score = 85, focusWeight = 30f, durationWeight = 35f, completionWeight = 5f, moodBonus = 2f)
            ),
            Session(
                id = 2L,
                vibeType = VibeType.AI_PROMPTING,
                startedAt = base.minusSeconds(86_400),
                endedAt = base.minusSeconds(86_400).plusSeconds(1800),
                postSessionMood = Mood.FLOW_STATE,
                productivityScore = ProductivityScore(score = 70, focusWeight = 28f, durationWeight = 25f, completionWeight = 5f, moodBonus = 1.5f)
            ),
            Session(
                id = 3L,
                vibeType = VibeType.DEEP_WORK,
                startedAt = base.minusSeconds(172_800),
                endedAt = base.minusSeconds(172_800).plusSeconds(2400),
                postSessionMood = Mood.FOCUSED,
                productivityScore = ProductivityScore(score = 90, focusWeight = 32f, durationWeight = 30f, completionWeight = 5f, moodBonus = 2f)
            )
        )
    }
}
