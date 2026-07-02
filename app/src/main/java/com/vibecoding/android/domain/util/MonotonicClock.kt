package com.vibecoding.android.domain.util

/**
 * Abstraction over the system's monotonic clock so timer logic can be tested
 * without real wall-clock delays.
 */
interface MonotonicClock {
    fun nowMs(): Long
}
