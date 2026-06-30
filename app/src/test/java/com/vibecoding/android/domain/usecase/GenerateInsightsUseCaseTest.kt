package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.InsightType
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class GenerateInsightsUseCaseTest {

    private val useCase = GenerateInsightsUseCase()

    @Test
    fun `empty sessions produce no insights`() {
        val insights = useCase.generate(emptyList())
        assertTrue(insights.isEmpty())
    }

    @Test
    fun `best day insight is generated with enough sessions`() {
        val sessions = (1..5).map { dayOffset ->
            Session(
                vibeType = VibeType.DEEP_WORK,
                startedAt = Instant.now().minusSeconds(dayOffset * 86400L),
                endedAt = Instant.now().minusSeconds(dayOffset * 86400L - 3600),
                postSessionMood = Mood.FOCUSED,
                productivityScore = ProductivityScore.calculate(
                    durationMinutes = 60,
                    moodEnergy = Mood.FOCUSED.energyLevel,
                    taskCompletionCount = 2,
                    vibeType = VibeType.DEEP_WORK
                )
            )
        }

        val insights = useCase.generate(sessions)
        assertTrue(insights.any { it.type == InsightType.PRODUCTIVITY })
    }

    @Test
    fun `power vibe insight is generated with multiple vibe types`() {
        val sessions = listOf(
            Session(
                vibeType = VibeType.DEEP_WORK,
                startedAt = Instant.now().minusSeconds(3600),
                endedAt = Instant.now(),
                productivityScore = ProductivityScore.calculate(
                    durationMinutes = 60,
                    moodEnergy = Mood.HIGH_ENERGY.energyLevel,
                    taskCompletionCount = 4,
                    vibeType = VibeType.DEEP_WORK
                )
            ),
            Session(
                vibeType = VibeType.DEBUGGING,
                startedAt = Instant.now().minusSeconds(7200),
                endedAt = Instant.now().minusSeconds(6600),
                productivityScore = ProductivityScore.calculate(
                    durationMinutes = 10,
                    moodEnergy = Mood.TIRED.energyLevel,
                    taskCompletionCount = 0,
                    vibeType = VibeType.DEBUGGING
                )
            )
        )

        val insights = useCase.generate(sessions)
        assertTrue(insights.any { it.type == InsightType.VIBE })
        assertEquals(VibeType.DEEP_WORK, insights.first { it.type == InsightType.VIBE }.relatedVibe)
    }
}
