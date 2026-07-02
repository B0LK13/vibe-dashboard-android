package com.vibecoding.android.domain.usecase

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import com.vibecoding.android.domain.model.TelemetrySummary
import com.vibecoding.android.domain.repository.TelemetryRepository
import java.time.LocalDate
import java.time.ZoneOffset
import javax.inject.Inject

/**
 * Aggregates telemetry events into a daily summary for dashboard display.
 */
class GetTelemetrySummaryUseCase @Inject constructor(
    private val telemetryRepository: TelemetryRepository
) {
    private val gson = Gson()

    suspend fun forDate(date: LocalDate = LocalDate.now()): TelemetrySummary {
        val start = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val events = telemetryRepository.getEventsInRange(start, end)

        val commits = events.filter { it.source == TelemetrySource.GIT && it.type == "git.commit.created" }
        val payloads = commits.map { parsePayload(it.payloadJson) }

        return TelemetrySummary(
            date = date,
            commitsToday = commits.size,
            filesChangedToday = payloads.sumOf { it.get("filesChanged")?.asInt ?: 0 },
            insertionsToday = payloads.sumOf { it.get("insertions")?.asInt ?: 0 },
            deletionsToday = payloads.sumOf { it.get("deletions")?.asInt ?: 0 },
            buildsSucceededToday = events.count { it.source == TelemetrySource.GRADLE && it.type == "gradle.build.succeeded" },
            buildsFailedToday = events.count { it.source == TelemetrySource.GRADLE && it.type == "gradle.build.failed" },
            deploysToday = events.count { it.source == TelemetrySource.ADB && it.type == "adb.deploy.succeeded" },
            aiPromptsToday = events.count { it.source == TelemetrySource.AI && it.type == "ai.prompt.detected" }
        )
    }

    private fun parsePayload(json: String): JsonObject {
        return try {
            gson.fromJson(json, JsonObject::class.java) ?: JsonObject()
        } catch (_: Exception) {
            JsonObject()
        }
    }
}
