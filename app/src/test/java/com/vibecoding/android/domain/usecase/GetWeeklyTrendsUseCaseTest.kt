package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

class GetWeeklyTrendsUseCaseTest {

    private val useCase = GetWeeklyTrendsUseCase()

    @Test
    fun `empty sessions returns empty list`() {
        val result = useCase(emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `single week aggregates one session`() {
        val monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val session = sampleSession(
            startedAt = monday.atStartOfDay(ZoneId.systemDefault()).toInstant(),
            durationMinutes = 60,
            score = 80
        )

        val result = useCase(listOf(session))

        assertEquals(1, result.size)
        assertEquals(monday, result[0].weekStart)
        assertEquals(1, result[0].totalSessions)
        assertEquals(60, result[0].totalDurationMinutes)
        assertEquals(80, result[0].averageScore)
    }

    @Test
    fun `multiple weeks are grouped and sorted`() {
        val thisMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val lastMonday = thisMonday.minusWeeks(1)

        val lastWeekSession = sampleSession(
            startedAt = lastMonday.atStartOfDay(ZoneId.systemDefault()).toInstant(),
            durationMinutes = 30,
            score = 60
        )
        val thisWeekSession = sampleSession(
            startedAt = thisMonday.atStartOfDay(ZoneId.systemDefault()).toInstant(),
            durationMinutes = 90,
            score = 90
        )

        val result = useCase(listOf(thisWeekSession, lastWeekSession))

        assertEquals(2, result.size)
        assertEquals(lastMonday, result[0].weekStart)
        assertEquals(thisMonday, result[1].weekStart)
        assertEquals(30, result[0].totalDurationMinutes)
        assertEquals(90, result[1].totalDurationMinutes)
    }

    @Test
    fun `average score ignores null scores`() {
        val monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val scoredSession = sampleSession(
            startedAt = monday.atStartOfDay(ZoneId.systemDefault()).toInstant(),
            durationMinutes = 60,
            score = 80
        )
        val unscoredSession = sampleSession(
            startedAt = monday.atStartOfDay(ZoneId.systemDefault()).toInstant().plusSeconds(3600),
            durationMinutes = 60,
            score = null
        )

        val result = useCase(listOf(scoredSession, unscoredSession))

        assertEquals(1, result.size)
        assertEquals(80, result[0].averageScore)
    }

    @Test
    fun `best day is the day with most minutes`() {
        val monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val tuesday = monday.plusDays(1)
        val mondaySession = sampleSession(
            startedAt = monday.atStartOfDay(ZoneId.systemDefault()).toInstant(),
            durationMinutes = 30,
            score = 70
        )
        val tuesdaySession = sampleSession(
            startedAt = tuesday.atStartOfDay(ZoneId.systemDefault()).toInstant(),
            durationMinutes = 90,
            score = 85
        )

        val result = useCase(listOf(mondaySession, tuesdaySession))

        assertEquals(1, result.size)
        assertEquals("Tuesday", result[0].bestDay)
    }

    private fun sampleSession(
        startedAt: Instant,
        durationMinutes: Int,
        score: Int?
    ): Session {
        return Session(
            id = 1L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = startedAt,
            endedAt = startedAt.plusSeconds(durationMinutes * 60L),
            productivityScore = score?.let {
                ProductivityScore(
                    score = it,
                    focusWeight = 25f,
                    durationWeight = 35f,
                    completionWeight = 5f,
                    moodBonus = 5f
                )
            }
        )
    }
}
