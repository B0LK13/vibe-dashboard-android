package com.vibecoding.android.data.ai.router

/**
 * Abstraction over routing analytics storage. Implementations may write to a
 * local DB, send to a server, or both.
 */
interface RouterAnalytics {
    suspend fun log(event: RouterAnalyticsEvent)
}
