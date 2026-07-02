package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.repository.TelemetryRepository
import javax.inject.Inject

/**
 * Use case for persisting telemetry events with duplicate suppression.
 */
class LogTelemetryEventUseCase @Inject constructor(
    private val telemetryRepository: TelemetryRepository
) {
    suspend fun invoke(event: TelemetryEvent): Boolean {
        if (telemetryRepository.eventExists(event.id)) {
            return false
        }
        telemetryRepository.logEvent(event)
        return true
    }

    suspend fun invokeAll(events: List<TelemetryEvent>): Int {
        val newEvents = events.filterNot { telemetryRepository.eventExists(it.id) }
        if (newEvents.isNotEmpty()) {
            telemetryRepository.logEvents(newEvents)
        }
        return newEvents.size
    }
}
