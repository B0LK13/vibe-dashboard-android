package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.BlockerCategory
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface BlockerRepository {
    suspend fun createBlocker(blocker: Blocker): Long
    suspend fun updateBlocker(blocker: Blocker)
    suspend fun deleteBlocker(blocker: Blocker)
    suspend fun getBlockerById(id: Long): Blocker?
    fun getBlockersBySessionStream(sessionId: Long): Flow<List<Blocker>>
    fun getAllBlockersStream(): Flow<List<Blocker>>
    suspend fun getBlockersInRange(start: Instant, end: Instant): List<Blocker>
    suspend fun getRecentBlockers(limit: Int): List<Blocker>
    suspend fun aggregateBlockersByCategory(
        start: Instant,
        end: Instant
    ): Map<BlockerCategory, BlockerAggregate>

    data class BlockerAggregate(
        val category: BlockerCategory,
        val count: Int,
        val totalTimeLostMinutes: Int
    )
}
