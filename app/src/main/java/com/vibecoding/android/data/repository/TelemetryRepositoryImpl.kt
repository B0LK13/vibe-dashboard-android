package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.TelemetryEventDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import com.vibecoding.android.domain.repository.TelemetryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-backed implementation of [TelemetryRepository].
 */
@Singleton
class TelemetryRepositoryImpl @Inject constructor(
    private val telemetryEventDao: TelemetryEventDao
) : TelemetryRepository {

    override suspend fun logEvent(event: TelemetryEvent) {
        telemetryEventDao.insert(event.toEntity())
    }

    override suspend fun logEvents(events: List<TelemetryEvent>) {
        telemetryEventDao.insertAll(events.map { it.toEntity() })
    }

    override fun getAllEventsStream(): Flow<List<TelemetryEvent>> {
        return telemetryEventDao.getAllStream().map { list -> list.map { it.toDomain() } }
    }

    override fun getEventsBySourceStream(source: TelemetrySource): Flow<List<TelemetryEvent>> {
        return telemetryEventDao.getBySourceStream(source.name).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getEventsInRange(
        startEpochMillis: Long,
        endEpochMillis: Long
    ): List<TelemetryEvent> {
        return telemetryEventDao.getInRange(startEpochMillis, endEpochMillis).map { it.toDomain() }
    }

    override suspend fun markProcessed(id: String) {
        telemetryEventDao.markProcessed(id)
    }

    override suspend fun eventExists(id: String): Boolean {
        return telemetryEventDao.countById(id) > 0
    }
}
