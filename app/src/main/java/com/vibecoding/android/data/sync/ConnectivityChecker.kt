package com.vibecoding.android.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * Lightweight connectivity check used to gate opt-in cloud metrics sync. In
 * Airplane Mode this returns false, so [CloudMetricsSyncAdapter] short-circuits
 * to [CloudMetricsSyncResult.Offline] and the app keeps working entirely
 * on-device.
 */
object ConnectivityChecker {
    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
