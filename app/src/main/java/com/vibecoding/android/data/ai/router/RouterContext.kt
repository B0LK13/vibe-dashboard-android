package com.vibecoding.android.data.ai.router

/**
 * Snapshot of device context used by [VibeAiRouter] to pick an AI tier.
 */
data class RouterContext(
    val batteryPct: Int,
    val isCharging: Boolean,
    val networkType: NetworkType,
    val isMetered: Boolean,
    val isMoving: Boolean = false,
    val hourOfDay: Int = 12
) {
    enum class NetworkType {
        WIFI,
        CELLULAR,
        NONE
    }
}
