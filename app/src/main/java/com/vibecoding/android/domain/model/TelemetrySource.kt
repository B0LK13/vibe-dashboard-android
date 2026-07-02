package com.vibecoding.android.domain.model

/**
 * Identifies the origin of a telemetry event ingested into Vibe Dashboard.
 */
enum class TelemetrySource {
    GIT,
    GRADLE,
    ADB,
    AI,
    MANUAL,
    SYSTEM
}
