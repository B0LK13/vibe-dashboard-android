package com.vibecoding.android.data.ai.router

/**
 * On-device AI adapter abstraction. Implementations talk to Gemini Nano or
 * another local model.
 */
interface NanoAdapter {

    /**
     * Checks whether the on-device model is ready to use.
     *
     * @return true if the model is downloaded and available.
     */
    suspend fun isAvailable(): Boolean

    /**
     * Generates text for the given prompt.
     *
     * @return [Result.success] with the generated text, or [Result.failure] if
     *         the model is unavailable or inference fails.
     */
    suspend fun generateText(prompt: String): Result<String>
}
