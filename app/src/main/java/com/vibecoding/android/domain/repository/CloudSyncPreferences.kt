package com.vibecoding.android.domain.repository

/**
 * User-controlled opt-in for the aggregate-metrics cloud sync feature. Default
 * is disabled; the app never touches the network for this feature unless the
 * user has explicitly turned it on and configured an endpoint.
 */
interface CloudSyncPreferences {
    suspend fun isEnabled(): Boolean
    suspend fun setEnabled(enabled: Boolean)
    suspend fun getEndpoint(): String?
    suspend fun setEndpoint(endpoint: String)
}
