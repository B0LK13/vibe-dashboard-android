package com.vibecoding.android.data.ai.router

/**
 * Request envelope passed to [VibeAiRouter].
 *
 * @property type Category of request; used for analytics and complexity scoring.
 * @property payload The raw prompt or command text.
 * @property allowCloud Whether the router is permitted to use a cloud model.
 * @property userPreferredTier If set, the router honors this tier unless it is impossible (e.g., cloud offline).
 */
data class RouterRequest(
    val type: RequestType,
    val payload: String,
    val allowCloud: Boolean = true,
    val userPreferredTier: Tier? = null
)
