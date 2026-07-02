package com.vibecoding.android.data.util

import android.os.SystemClock
import com.vibecoding.android.domain.util.MonotonicClock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemMonotonicClock @Inject constructor() : MonotonicClock {
    override fun nowMs(): Long = SystemClock.elapsedRealtime()
}
