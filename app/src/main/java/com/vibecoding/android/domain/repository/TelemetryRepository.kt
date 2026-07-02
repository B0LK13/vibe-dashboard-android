package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import kotlinx.coroutines.flow.Flow

/**
 * Repository for persisting and querying local telemetry events.
 */
interface TelemetryRepository {
    suspend fun logEvent(event: TelemetryEvent)
    suspend fun logEvents(events: List<TelemetryEvent>)
    fun getAllEventsStream(): Flow<List<TelemetryEvent>>
    fun getEventsBySourceStream(source: TelemetrySource): Flow<List<TelemetryEvent>>
    suspend fun getEventsInRange(startEpochMillis: Long, endEpochMillis: Long): List<TelemetryEvent>
    suspend fun markProcessed(id: String)
    suspend fun eventExists(id: String): Boolean
}
