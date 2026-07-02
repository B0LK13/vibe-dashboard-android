package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.repository.MorningBriefPreferences
import javax.inject.Inject

/**
 * Marks the morning brief as shown for today so it is not displayed again.
 */
class MarkMorningBriefShownUseCase @Inject constructor(
    private val preferences: MorningBriefPreferences
) {
    suspend operator fun invoke() = preferences.markBriefShownToday()
}
