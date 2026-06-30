package com.vibecoding.android.data.ai.router

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.system.measureTimeMillis

/**
 * Central decision point for all AI-powered requests in the app.
 *
 * The router chooses between on-device [Tier.NANO] and remote [Tier.CLOUD]
 * based on the current device context, request complexity, and user preference.
 */
@Singleton
class VibeAiRouter @Inject constructor(
    private val contextCollector: ContextCollector,
    private val complexityScorer: ComplexityScorer,
    private val nanoAdapter: NanoAdapter,
    private val cloudAdapter: CloudAdapter,
    private val analytics: RouterAnalytics
) {

    /**
     * Routes [request] to the best available tier and returns the generated result.
     */
    suspend fun route(request: RouterRequest): Result<RouterResponse> = withContext(Dispatchers.IO) {
        val context = contextCollector.collect()
        val complexity = complexityScorer.score(request)
        val isComplex = complexityScorer.isComplex(complexity)
        val nanoAvailable = nanoAdapter.isAvailable()

        val preferredTier = request.userPreferredTier
        val chosenTier = when {
            preferredTier != null && canUseTier(preferredTier, request, context, nanoAvailable) -> preferredTier
            !request.allowCloud -> Tier.NANO
            context.networkType == RouterContext.NetworkType.NONE -> Tier.NANO
            context.batteryPct <= LOW_BATTERY_THRESHOLD && !context.isCharging -> Tier.NANO
            context.isMetered -> Tier.NANO
            isComplex && context.networkType == RouterContext.NetworkType.WIFI && context.isCharging -> Tier.CLOUD
            else -> Tier.NANO
        }

        val wasOverridden = preferredTier != null && preferredTier == chosenTier

        val start = Instant.now()
        val result = when (chosenTier) {
            Tier.NANO -> {
                if (!nanoAvailable) {
                    if (request.allowCloud && context.networkType != RouterContext.NetworkType.NONE) {
                        runCloud(request, start, wasOverridden, complexity, context)
                    } else {
                        Result.failure(IllegalStateException("On-device AI unavailable and cloud disabled."))
                    }
                } else {
                    runNano(request, start, wasOverridden, complexity, context)
                }
            }
            Tier.CLOUD -> runCloud(request, start, wasOverridden, complexity, context)
            Tier.LOCAL -> Result.success(
                RouterResponse(
                    tierUsed = Tier.LOCAL,
                    resultText = request.payload,
                    latencyMs = 0L,
                    wasOverridden = wasOverridden
                )
            )
        }

        result
    }

    private suspend fun runNano(
        request: RouterRequest,
        start: Instant,
        wasOverridden: Boolean,
        complexity: Int,
        context: RouterContext
    ): Result<RouterResponse> {
        lateinit var response: RouterResponse
        val latency = measureTimeMillis {
            response = nanoAdapter.generateText(request.payload)
                .map { text ->
                    RouterResponse(
                        tierUsed = Tier.NANO,
                        resultText = text,
                        latencyMs = 0L,
                        wasOverridden = wasOverridden
                    )
                }
                .getOrElse { e ->
                    RouterResponse(
                        tierUsed = Tier.NANO,
                        resultText = "On-device AI failed: ${e.message}",
                        latencyMs = 0L,
                        wasOverridden = wasOverridden
                    )
                }
        }
        val final = response.copy(latencyMs = latency)
        logAnalytics(request, final, complexity, context)
        return if (final.resultText.startsWith("On-device AI failed")) {
            Result.failure(IllegalStateException(final.resultText))
        } else {
            Result.success(final)
        }
    }

    private suspend fun runCloud(
        request: RouterRequest,
        start: Instant,
        wasOverridden: Boolean,
        complexity: Int,
        context: RouterContext
    ): Result<RouterResponse> {
        lateinit var response: RouterResponse
        val latency = measureTimeMillis {
            response = cloudAdapter.generateText(request.payload)
                .map { text ->
                    RouterResponse(
                        tierUsed = Tier.CLOUD,
                        resultText = text,
                        latencyMs = 0L,
                        wasOverridden = wasOverridden
                    )
                }
                .getOrElse { e ->
                    RouterResponse(
                        tierUsed = Tier.CLOUD,
                        resultText = "Cloud AI failed: ${e.message}",
                        latencyMs = 0L,
                        wasOverridden = wasOverridden
                    )
                }
        }
        val final = response.copy(latencyMs = latency)
        logAnalytics(request, final, complexity, context)
        return if (final.resultText.startsWith("Cloud AI failed")) {
            Result.failure(IllegalStateException(final.resultText))
        } else {
            Result.success(final)
        }
    }

    private suspend fun logAnalytics(
        request: RouterRequest,
        response: RouterResponse,
        complexity: Int,
        context: RouterContext
    ) {
        runCatching {
            analytics.log(
                RouterAnalyticsEvent(
                    requestType = request.type.name,
                    chosenTier = response.tierUsed.name,
                    complexityScore = complexity,
                    batteryPct = context.batteryPct,
                    isCharging = context.isCharging,
                    networkType = context.networkType.name,
                    isMetered = context.isMetered,
                    latencyMs = response.latencyMs,
                    wasOverridden = response.wasOverridden
                )
            )
        }
    }

    private fun canUseTier(
        tier: Tier,
        request: RouterRequest,
        context: RouterContext,
        nanoAvailable: Boolean
    ): Boolean {
        return when (tier) {
            Tier.NANO -> nanoAvailable
            Tier.CLOUD -> request.allowCloud && context.networkType != RouterContext.NetworkType.NONE
            Tier.LOCAL -> true
        }
    }

    companion object {
        const val LOW_BATTERY_THRESHOLD = 20
    }
}
