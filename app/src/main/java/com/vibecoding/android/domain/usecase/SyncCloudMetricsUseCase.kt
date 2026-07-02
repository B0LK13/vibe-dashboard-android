package com.vibecoding.android.domain.usecase

import android.content.Context
import com.vibecoding.android.data.sync.CloudMetricsSyncAdapter
import com.vibecoding.android.data.sync.CloudMetricsSyncResult
import com.vibecoding.android.data.sync.ConnectivityChecker
import com.vibecoding.android.domain.repository.CloudSyncPreferences
import com.vibecoding.android.domain.repository.SessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Explicit, user-initiated aggregate metrics sync. Safe to call even when the
 * feature is disabled or the device is offline — [CloudMetricsSyncAdapter]
 * short-circuits to [CloudMetricsSyncResult.Disabled] / [CloudMetricsSyncResult.Offline]
 * without touching the network or reading session data in that case.
 */
class SyncCloudMetricsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val cloudSyncPreferences: CloudSyncPreferences,
    private val cloudMetricsSyncAdapter: CloudMetricsSyncAdapter,
    @ApplicationContext private val context: Context
) {
    suspend operator fun invoke(): CloudMetricsSyncResult {
        val enabled = cloudSyncPreferences.isEnabled()
        if (!enabled) return CloudMetricsSyncResult.Disabled

        val online = ConnectivityChecker.isOnline(context)
        if (!online) return CloudMetricsSyncResult.Offline

        val endpoint = cloudSyncPreferences.getEndpoint()
        if (endpoint.isNullOrBlank()) {
            return CloudMetricsSyncResult.Failure("No cloud endpoint configured")
        }

        val sessions = sessionRepository.getSessionsInRange(
            start = Instant.now().minus(3650, ChronoUnit.DAYS),
            end = Instant.now()
        )
        return cloudMetricsSyncAdapter.sync(endpoint, sessions, cloudEnabled = true, online = true)
    }
}
