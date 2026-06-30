package com.vibecoding.android.data.ai.router

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Placeholder cloud adapter for Phase 1.
 *
 * It returns a canned response so the routing and UI layers can be tested
 * end-to-end before a real `personal-api-hub` endpoint is wired up.
 */
@Singleton
class StubCloudAdapter @Inject constructor() : CloudAdapter {

    override suspend fun generateText(prompt: String): Result<String> {
        return Result.success(
            "[Cloud stub] Here is a richer, cloud-generated take on your request.\n\nPrompt: ${prompt.take(80)}..."
        )
    }
}
