package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class GetFocusWidgetSnapshotUseCaseTest {

    private val useCase = GetFocusWidgetSnapshotUseCase()
    private val today: LocalDate = LocalDate.of(2026, 7, 1)

    private fun session(date: LocalDate, minutes: Long, isActive: Boolean = false) =
        Session(
            vibeType = VibeType.DEEP_WORK,
            startedAt = date.atTime(9, 0).atOffset(ZoneOffset.UTC).toInstant(),
            endedAt = if (isActive) null else date.atTime(9, 0).atOffset(ZoneOffset.UTC).toInstant().plusSeconds(minutes * 60)
        )

    @Test fun computesTodaysMinutesAndCarriesStreakThrough() {
        val sessions = listOf(
            session(today, 40),
            session(today, 20),
            session(today.minusDays(1), 30)
        )

        val snapshot = useCase(sessions, streakDays = 3, today = today)

        assertEquals(60L, snapshot.todayMinutes)
        assertEquals(3, snapshot.currentStreak)
    }

    @Test fun emptyHistoryIsZeroMinutes() {
        val snapshot = useCase(emptyList(), streakDays = 0, today = today)

        assertEquals(0L, snapshot.todayMinutes)
        assertEquals(0, snapshot.currentStreak)
    }

    @Test fun activeSessionsAreExcludedFromTotals() {
        val active = session(today, minutes = 0, isActive = true)
        val snapshot = useCase(listOf(active, session(today, 25)), streakDays = 1, today = today)

        assertEquals(25L, snapshot.todayMinutes)
    }
}
