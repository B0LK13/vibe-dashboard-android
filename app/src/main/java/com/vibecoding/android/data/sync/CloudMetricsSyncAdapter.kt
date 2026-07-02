package com.vibecoding.android.data.sync

import com.vibecoding.android.domain.model.Session
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Result of an explicit, user-initiated cloud metrics sync.
 */
sealed class CloudMetricsSyncResult {
    /** Cloud sync is not opted into — the default. Nothing is transmitted. */
    data object Disabled : CloudMetricsSyncResult()

    /** Device is offline (e.g. Airplane Mode). Nothing is transmitted. */
    data object Offline : CloudMetricsSyncResult()

    data class Success(val sessionCount: Int, val statusCode: Int) : CloudMetricsSyncResult()
    data class Failure(val message: String) : CloudMetricsSyncResult()
}

/** Abstraction over the network so the adapter stays unit-testable. */
interface CloudTransport {
    /** POSTs [jsonBody] to [url] and returns the HTTP status code. */
    fun post(url: String, jsonBody: String): Int
}

/**
 * Real HTTPS transport backing [CloudMetricsSyncAdapter]. Only ever invoked
 * when the user has explicitly opted into cloud sync and the device is online.
 */
@Singleton
class HttpCloudTransport @Inject constructor() : CloudTransport {
    private val timeoutMs = 10_000

    override fun post(url: String, jsonBody: String): Int {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            connection.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            connection.responseCode
        } finally {
            connection.disconnect()
        }
    }
}

/**
 * Opt-in, privacy-preserving aggregate metrics sync, separate from the app's
 * mutation-queue [RemoteSyncDataSource] pipeline. Design constraints, all
 * enforced here:
 *
 *  - **Opt-in only.** No sync happens unless [cloudEnabled] is true (default OFF
 *    via [com.vibecoding.android.domain.repository.CloudSyncPreferences]), so the
 *    app never touches the network on its own for this feature.
 *  - **Aggregates only.** The payload is derived focus metrics (counts, minutes,
 *    average score). Notes, tags, and prompt bodies are NEVER included, so no
 *    user content leaves the device.
 *  - **HTTPS only.** Plaintext endpoints are rejected before any bytes are sent.
 */
@Singleton
class CloudMetricsSyncAdapter @Inject constructor(private val transport: CloudTransport) {

    fun sync(
        endpoint: String,
        sessions: List<Session>,
        cloudEnabled: Boolean,
        online: Boolean,
    ): CloudMetricsSyncResult {
        if (!cloudEnabled) return CloudMetricsSyncResult.Disabled
        if (!online) return CloudMetricsSyncResult.Offline
        if (!endpoint.startsWith("https://")) {
            return CloudMetricsSyncResult.Failure("Cloud endpoint must use HTTPS")
        }
        val body = buildPayload(sessions)
        return runCatching { transport.post(endpoint, body) }.fold(
            onSuccess = { code ->
                if (code in 200..299) CloudMetricsSyncResult.Success(sessions.size, code)
                else CloudMetricsSyncResult.Failure("HTTP $code")
            },
            onFailure = { CloudMetricsSyncResult.Failure(it.message ?: "network error") },
        )
    }

    /**
     * Builds the aggregate-only JSON payload. Intentionally hand-built (no
     * reflection over the domain model) so it is impossible for note or tag
     * text to leak in via a forgotten field.
     */
    fun buildPayload(sessions: List<Session>): String {
        val completed = sessions.filter { !it.isActive }
        val totalFocusMinutes = completed.sumOf { it.duration.toMinutes() }
        val sessionCount = completed.size
        val averageScore = completed.mapNotNull { it.productivityScore?.score }
            .takeIf { it.isNotEmpty() }?.average() ?: 0.0
        val totalCompletedTasks = completed.sumOf { it.taskCompletionCount }
        return buildString {
            append('{')
            append("\"schema\":\"vibe-metrics-v1\",")
            append("\"sessionCount\":").append(sessionCount).append(',')
            append("\"totalFocusMinutes\":").append(totalFocusMinutes).append(',')
            append("\"averageScore\":").append(String.format(java.util.Locale.ROOT, "%.1f", averageScore)).append(',')
            append("\"totalCompletedTasks\":").append(totalCompletedTasks)
            append('}')
        }
    }
}
