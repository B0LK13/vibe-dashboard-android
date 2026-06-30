package com.vibecoding.android.data.ai.router

import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * [NanoAdapter] implementation backed by ML Kit GenAI Prompt API and
 * Gemini Nano / AICore.
 */
@Singleton
class MlKitNanoAdapter @Inject constructor() : NanoAdapter {

    private val generationClient by lazy { Generation.getClient() }

    override suspend fun isAvailable(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            generationClient.checkStatus() == FeatureStatus.AVAILABLE
        }.getOrDefault(false)
    }

    override suspend fun generateText(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val status = generationClient.checkStatus()
            if (status != FeatureStatus.AVAILABLE) {
                throw IllegalStateException("On-device model not available: $status")
            }

            val response = generationClient.generateContent(prompt)
            response.candidates.firstOrNull()?.text
                ?: throw IllegalStateException("Empty on-device response")
        }
    }
}
