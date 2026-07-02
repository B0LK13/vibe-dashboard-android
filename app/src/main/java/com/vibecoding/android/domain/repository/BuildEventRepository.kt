package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.BuildEvent
import com.vibecoding.android.domain.model.BuildOutcome
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface BuildEventRepository {
    suspend fun createBuildEvent(event: BuildEvent): Long
    suspend fun deleteBuildEvent(event: BuildEvent)
    suspend fun getBuildEventById(id: Long): BuildEvent?
    fun getBuildEventsByProjectStream(projectId: Long): Flow<List<BuildEvent>>
    fun getAllBuildEventsStream(): Flow<List<BuildEvent>>
    suspend fun getBuildEventsInRange(start: Instant, end: Instant): List<BuildEvent>
    suspend fun getRecentBuildEvents(limit: Int): List<BuildEvent>
    suspend fun aggregateBuildEventsByProjectAndOutcome(
        start: Instant,
        end: Instant
    ): Map<Long, Map<BuildOutcome, Int>>
}
