package com.vibecoding.android.data.ai.router

/**
 * Result of a routed AI request.
 *
 * @property tierUsed The tier that actually produced the result.
 * @property resultText Generated text, or a local execution result.
 * @property latencyMs Wall-clock time for the model call.
 * @property wasOverridden True if the user's preferred tier was honored.
 */
data class RouterResponse(
    val tierUsed: Tier,
    val resultText: String,
    val latencyMs: Long,
    val wasOverridden: Boolean = false
)
