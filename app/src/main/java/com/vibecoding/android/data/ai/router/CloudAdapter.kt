package com.vibecoding.android.data.ai.router

/**
 * Remote AI adapter abstraction. Implementations talk to a cloud model such as
 * Claude or GPT via an intermediate proxy like `model-router` or
 * `personal-api-hub`.
 */
interface CloudAdapter {

    /**
     * Generates text for the given prompt on a remote model.
     *
     * @return [Result.success] with the generated text, or [Result.failure] if
     *         the network call fails.
     */
    suspend fun generateText(prompt: String): Result<String>
}
