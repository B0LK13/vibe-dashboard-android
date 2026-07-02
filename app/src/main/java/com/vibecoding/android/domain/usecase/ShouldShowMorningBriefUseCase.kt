package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.repository.MorningBriefPreferences
import javax.inject.Inject

/**
 * Returns true when the morning brief has not yet been shown today.
 */
class ShouldShowMorningBriefUseCase @Inject constructor(
    private val preferences: MorningBriefPreferences
) {
    suspend operator fun invoke(): Boolean = !preferences.isBriefShownToday()
}
