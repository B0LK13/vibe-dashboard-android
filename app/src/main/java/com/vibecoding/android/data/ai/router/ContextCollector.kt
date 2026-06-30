package com.vibecoding.android.data.ai.router

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Collects device context needed by [VibeAiRouter].
 *
 * Phase 1 focuses on battery, charging, and network. Motion/activity
 * recognition can be added in Phase 3 without changing the router contract.
 */
@Singleton
class ContextCollector @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun collect(): RouterContext {
        val batteryStatus = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val batteryPct = batteryStatus?.let { intent ->
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) {
                (level * 100 / scale)
            } else {
                100
            }
        } ?: 100

        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL

        val (networkType, isMetered) = readNetworkState()

        return RouterContext(
            batteryPct = batteryPct,
            isCharging = isCharging,
            networkType = networkType,
            isMetered = isMetered
        )
    }

    private fun readNetworkState(): Pair<RouterContext.NetworkType, Boolean> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return RouterContext.NetworkType.NONE to false

        val activeNetwork = cm.activeNetwork ?: return RouterContext.NetworkType.NONE to false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return RouterContext.NetworkType.NONE to false

        val networkType = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> RouterContext.NetworkType.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> RouterContext.NetworkType.CELLULAR
            else -> RouterContext.NetworkType.NONE
        }

        val isMetered = cm.isActiveNetworkMetered
        return networkType to isMetered
    }
}
