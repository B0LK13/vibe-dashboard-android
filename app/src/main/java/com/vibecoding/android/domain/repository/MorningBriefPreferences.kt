package com.vibecoding.android.domain.repository

/**
 * Persistence contract for the daily morning brief visibility state.
 */
interface MorningBriefPreferences {

    /**
     * Returns true if the morning brief has already been shown today.
     */
    suspend fun isBriefShownToday(): Boolean

    /**
     * Marks the morning brief as shown for today.
     */
    suspend fun markBriefShownToday()
}
