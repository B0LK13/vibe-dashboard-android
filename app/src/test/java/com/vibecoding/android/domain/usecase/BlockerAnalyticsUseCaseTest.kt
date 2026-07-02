package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.repository.BlockerRepository
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class BlockerAnalyticsUseCaseTest {

    private val useCase = BlockerAnalyticsUseCase(mockk(relaxed = true))

    @Test
    fun `empty blockers produce zero analytics`() {
        val analytics = useCase.computeAnalytics(emptyList())

        assertEquals(0, analytics.totalBlockers)
        assertEquals(0, analytics.totalTimeLostMinutes)
        assertNull(analytics.topCategory)
        assertEquals(0, analytics.topCategoryTimeLostMinutes)
        assertEquals(emptyList<BlockerCause>(), analytics.causes)
    }

    @Test
    fun `analytics sums blockers and time lost`() {
        val blockers = listOf(
            blocker(BlockerCategory.BUILD_ERROR, 15),
            blocker(BlockerCategory.BUILD_ERROR, 20),
            blocker(BlockerCategory.AI_MISUNDERSTANDING, 10)
        )

        val analytics = useCase.computeAnalytics(blockers)

        assertEquals(3, analytics.totalBlockers)
        assertEquals(45, analytics.totalTimeLostMinutes)
        assertEquals(BlockerCategory.BUILD_ERROR, analytics.topCategory)
        assertEquals(35, analytics.topCategoryTimeLostMinutes)
        assertEquals(2, analytics.causes.size)
        assertEquals(BlockerCategory.BUILD_ERROR, analytics.causes[0].category)
        assertEquals(2, analytics.causes[0].count)
        assertEquals(35, analytics.causes[0].totalTimeLostMinutes)
    }

    @Test
    fun `negative time lost is coerced to zero`() {
        val blockers = listOf(
            blocker(BlockerCategory.UNKNOWN, -5)
        )

        val analytics = useCase.computeAnalytics(blockers)

        assertEquals(0, analytics.totalTimeLostMinutes)
    }

    @Test
    fun `old blockers outside lookback window are excluded`() {
        val old = blocker(
            BlockerCategory.BUILD_ERROR,
            60,
            createdAt = Instant.now().minus(100, ChronoUnit.DAYS)
        )
        val recent = blocker(
            BlockerCategory.LOGIC_BUG,
            20,
            createdAt = Instant.now().minus(5, ChronoUnit.DAYS)
        )

        val analytics = useCase.computeAnalytics(listOf(old, recent), lookbackDays = 90)

        assertEquals(1, analytics.totalBlockers)
        assertEquals(20, analytics.totalTimeLostMinutes)
        assertEquals(BlockerCategory.LOGIC_BUG, analytics.topCategory)
    }

    private fun blocker(
        category: BlockerCategory,
        minutes: Int,
        createdAt: Instant = Instant.now()
    ) = Blocker(
        sessionId = 1L,
        category = category,
        description = "",
        timeLostMinutes = minutes,
        createdAt = createdAt
    )
}
