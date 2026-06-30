package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.Insight
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface InsightRepository {
    suspend fun saveInsight(insight: Insight): Long
    suspend fun saveInsights(insights: List<Insight>): List<Long>
    suspend fun markAsRead(insight: Insight)
    suspend fun deleteInsight(insight: Insight)
    suspend fun deleteInsightsGeneratedBefore(before: Instant)
    fun getAllInsightsStream(): Flow<List<Insight>>
    fun getUnreadInsightsStream(limit: Int): Flow<List<Insight>>
    fun getUnreadCountStream(): Flow<Int>
    suspend fun regenerateInsightsFromSessions(sessions: List<com.vibecoding.android.domain.model.Session>): List<Insight>
}
