package com.vibecoding.android.domain.model

import com.vibecoding.android.data.ai.router.Tier

/**
 * A post-session review generated locally or by the on-device AI router.
 */
data class SessionReview(
    val summary: String,
    val nextTaskSuggestion: String,
    val tierUsed: Tier = Tier.LOCAL
)
