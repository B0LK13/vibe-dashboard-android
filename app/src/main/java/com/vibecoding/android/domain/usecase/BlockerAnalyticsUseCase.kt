package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.repository.BlockerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Analytics summary of blockers and lost time.
 */
data class BlockerAnalytics(
    val totalBlockers: Int,
    val totalTimeLostMinutes: Int,
    val topCategory: BlockerCategory?,
    val topCategoryTimeLostMinutes: Int,
    val causes: List<BlockerCause>
)

/**
 * A single blocker cause aggregated over a time window.
 */
data class BlockerCause(
    val category: BlockerCategory,
    val count: Int,
    val totalTimeLostMinutes: Int
)

class BlockerAnalyticsUseCase @Inject constructor(
    private val blockerRepository: BlockerRepository
) {

    /**
     * Returns a live analytics summary for the last [lookbackDays] days.
     */
    operator fun invoke(lookbackDays: Int = 90): Flow<BlockerAnalytics> {
        return blockerRepository.getAllBlockersStream().map { blockers ->
            computeAnalytics(blockers, lookbackDays)
        }
    }

    /**
     * Computes analytics for the provided blockers, filtering to the last [lookbackDays] days.
     */
    fun computeAnalytics(blockers: List<Blocker>, lookbackDays: Int = 90): BlockerAnalytics {
        val cutoff = Instant.now().minus(lookbackDays.toLong(), ChronoUnit.DAYS)
        val recent = blockers.filter { it.createdAt.isAfter(cutoff) || it.createdAt == cutoff }

        val byCategory = recent.groupBy { it.category }
            .map { (category, list) ->
                BlockerCause(
                    category = category,
                    count = list.size,
                    totalTimeLostMinutes = list.sumOf { it.timeLostMinutes.coerceAtLeast(0) }
                )
            }
            .sortedByDescending { it.totalTimeLostMinutes }

        val totalBlockers = recent.size
        val totalTimeLost = recent.sumOf { it.timeLostMinutes.coerceAtLeast(0) }
        val top = byCategory.firstOrNull()

        return BlockerAnalytics(
            totalBlockers = totalBlockers,
            totalTimeLostMinutes = totalTimeLost,
            topCategory = top?.category,
            topCategoryTimeLostMinutes = top?.totalTimeLostMinutes ?: 0,
            causes = byCategory
        )
    }
}
