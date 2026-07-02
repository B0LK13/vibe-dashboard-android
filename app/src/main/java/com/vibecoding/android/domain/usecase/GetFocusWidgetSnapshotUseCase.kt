package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.FocusWidgetSnapshot
import com.vibecoding.android.domain.model.Session
import java.time.LocalDate
import java.time.ZoneOffset
import javax.inject.Inject

/**
 * Computes the [FocusWidgetSnapshot] rendered by the home-screen widget. Pure
 * computation over already-fetched data so it stays unit-testable without Room
 * or Glance; the widget provider is responsible for fetching [sessions] and
 * [streakDays] and calling this.
 */
class GetFocusWidgetSnapshotUseCase @Inject constructor() {

    operator fun invoke(
        sessions: List<Session>,
        streakDays: Int,
        today: LocalDate = LocalDate.now(ZoneOffset.UTC)
    ): FocusWidgetSnapshot {
        val todayMinutes = sessions
            .filter { !it.isActive }
            .filter { it.startedAt.atOffset(ZoneOffset.UTC).toLocalDate() == today }
            .sumOf { it.duration.toMinutes() }

        return FocusWidgetSnapshot(todayMinutes = todayMinutes, currentStreak = streakDays)
    }
}
