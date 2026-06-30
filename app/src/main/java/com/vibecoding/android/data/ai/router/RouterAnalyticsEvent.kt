package com.vibecoding.android.data.ai.router

/**
 * Snapshot of a single routing decision, suitable for logging to analytics.
 */
data class RouterAnalyticsEvent(
    val requestType: String,
    val chosenTier: String,
    val complexityScore: Int,
    val batteryPct: Int,
    val isCharging: Boolean,
    val networkType: String,
    val isMetered: Boolean,
    val latencyMs: Long,
    val wasOverridden: Boolean
)
