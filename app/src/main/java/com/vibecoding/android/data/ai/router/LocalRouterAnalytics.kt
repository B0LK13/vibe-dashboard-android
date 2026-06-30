package com.vibecoding.android.data.ai.router

import com.vibecoding.android.data.local.dao.RouterAnalyticsDao
import com.vibecoding.android.data.local.entity.RouterAnalyticsEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalRouterAnalytics @Inject constructor(
    private val routerAnalyticsDao: RouterAnalyticsDao
) : RouterAnalytics {

    override suspend fun log(event: RouterAnalyticsEvent) {
        routerAnalyticsDao.insert(
            RouterAnalyticsEntity(
                requestType = event.requestType,
                chosenTier = event.chosenTier,
                complexityScore = event.complexityScore,
                batteryPct = event.batteryPct,
                isCharging = event.isCharging,
                networkType = event.networkType,
                isMetered = event.isMetered,
                latencyMs = event.latencyMs,
                wasOverridden = event.wasOverridden
            )
        )
    }
}
