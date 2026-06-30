package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Local record of a [com.vibecoding.android.data.ai.router.VibeAiRouter] decision.
 */
@Entity(tableName = "router_analytics")
data class RouterAnalyticsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val requestType: String,
    val chosenTier: String,
    val complexityScore: Int,
    val batteryPct: Int,
    val isCharging: Boolean,
    val networkType: String,
    val isMetered: Boolean,
    val latencyMs: Long,
    val wasOverridden: Boolean,
    val createdAt: Instant = Instant.now()
)
