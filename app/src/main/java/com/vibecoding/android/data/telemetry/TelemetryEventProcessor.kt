package com.vibecoding.android.data.telemetry

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.UUID
import javax.inject.Inject

internal data class TelemetryEnvelope(
    @SerializedName("id") val id: String?,
    @SerializedName("timestamp") val timestamp: String?,
    @SerializedName("source") val source: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("repoPath") val repoPath: String?,
    @SerializedName("projectId") val projectId: Long?,
    @SerializedName("durationMs") val durationMs: Long?,
    @SerializedName("status") val status: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("summary") val summary: String?,
    @SerializedName("payloadJson") val payloadJson: String?
)

/**
 * Parses JSON telemetry envelopes into normalized [TelemetryEvent] domain models.
 */
class TelemetryEventProcessor @Inject constructor() {

    private val gson = Gson()

    fun parse(json: String): Result<TelemetryEvent> {
        return try {
            val envelope = gson.fromJson(json, TelemetryEnvelope::class.java)
                ?: return Result.failure(IllegalArgumentException("Empty envelope"))

            val source = TelemetrySource.valueOf(requireNotNull(envelope.source) { "source required" })
            val timestamp = parseTimestamp(requireNotNull(envelope.timestamp) { "timestamp required" })

            Result.success(
                TelemetryEvent(
                    id = envelope.id ?: UUID.randomUUID().toString(),
                    timestamp = timestamp,
                    source = source,
                    type = requireNotNull(envelope.type) { "type required" },
                    repoPath = envelope.repoPath?.redactPath(),
                    projectId = envelope.projectId,
                    durationMs = envelope.durationMs,
                    status = envelope.status,
                    title = envelope.title,
                    summary = envelope.summary,
                    payloadJson = envelope.payloadJson ?: "{}"
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseTimestamp(value: String): Instant {
        return try {
            Instant.parse(value)
        } catch (_: DateTimeParseException) {
            Instant.ofEpochMilli(value.toLongOrNull() ?: System.currentTimeMillis())
        }
    }

    private fun String.redactPath(): String {
        val home = System.getProperty("user.home") ?: return this
        return this.replace(home, "~")
    }
}
