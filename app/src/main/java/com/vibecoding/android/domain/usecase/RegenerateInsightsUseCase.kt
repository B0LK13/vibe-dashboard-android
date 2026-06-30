package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.repository.InsightRepository
import com.vibecoding.android.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class RegenerateInsightsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val insightRepository: InsightRepository
) {
    suspend fun regenerate(lookbackDays: Long = 90): List<Insight> {
        val now = Instant.now()
        val start = now.minus(lookbackDays, ChronoUnit.DAYS)
        val sessions = sessionRepository.getSessionsInRange(start, now)

        insightRepository.deleteInsightsGeneratedBefore(now)

        return insightRepository.regenerateInsightsFromSessions(sessions)
    }
}
