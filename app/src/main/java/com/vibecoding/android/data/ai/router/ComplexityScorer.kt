package com.vibecoding.android.data.ai.router

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Labels a request as simple or complex using cheap heuristics.
 *
 * This is intentionally rule-based for Phase 1. A future phase can replace
 * the heuristic with a tiny on-device classifier or learned thresholds.
 */
@Singleton
class ComplexityScorer @Inject constructor() {

    fun score(request: RouterRequest): Int {
        val text = request.payload.lowercase()
        val wordCount = request.payload.split(Regex("\\s+")).size

        var score = 0

        // Length matters: longer prompts are more likely to need a large model.
        score += when {
            wordCount > 200 -> 50
            wordCount > 80 -> 30
            wordCount > 40 -> 15
            else -> 0
        }

        // Keyword triggers.
        score += COMPLEX_TRIGGERS.count { Regex(it).containsMatchIn(text) } * 20
        score += MID_TRIGGERS.count { Regex(it).containsMatchIn(text) } * 10

        // Request type modifiers.
        score += when (request.type) {
            RequestType.MORNING_BRIEF -> if (wordCount > 50) 10 else 0
            RequestType.SESSION_REVIEW -> if (wordCount > 60) 10 else 0
            RequestType.INSIGHT -> if (wordCount > 80) 15 else 0
            RequestType.PROOFREAD -> if (wordCount > 30) 15 else 5
            RequestType.QUESTION -> if (wordCount > 60) 20 else 0
            else -> 0
        }

        return score.coerceIn(0, 100)
    }

    fun isComplex(score: Int): Boolean = score >= COMPLEXITY_THRESHOLD

    companion object {
        const val COMPLEXITY_THRESHOLD = 45

        private val COMPLEX_TRIGGERS = listOf(
            "\\b(refactor|implement|architect|design|debug|analyze|explain.*detail|compare|tradeoff|pros.*cons)\\b",
            "\\b(write.*test|generate.*code|create.*class|build.*system|performance|optimize)\\b",
            "\\b(why|how does|what is the difference|when should|best practice)\\b"
        )

        private val MID_TRIGGERS = listOf(
            "\\b(fix|correct|update|rename|add.*param|change.*to|convert.*function)\\b",
            "\\b(what does.*do|how do i|step by step|give me an? example)\\b",
            "\\b(review|check|look at|improve|clean up|simplify)\\b"
        )
    }
}
