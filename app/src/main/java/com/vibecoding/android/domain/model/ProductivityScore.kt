package com.vibecoding.android.domain.model

/**
 * Algorithm-driven productivity score for a session or time period.
 */
data class ProductivityScore(
    val score: Int,
    val focusWeight: Float,
    val durationWeight: Float,
    val completionWeight: Float,
    val moodBonus: Float
) {
    init {
        require(score in 0..100) { "Productivity score must be between 0 and 100" }
    }

    companion object {
        fun calculate(
            durationMinutes: Long,
            moodEnergy: Int,
            taskCompletionCount: Int,
            vibeType: VibeType
        ): ProductivityScore {
            val durationWeight = (durationMinutes.coerceIn(0, 180) / 180f) * 40f
            val focusWeight = (moodEnergy.coerceIn(1, 5) / 5f) * 35f
            val completionWeight = taskCompletionCount.coerceIn(0, 10) * 2.5f
            val vibeBonus = when (vibeType) {
                VibeType.DEEP_WORK -> 2f
                VibeType.AI_PROMPTING -> 1.5f
                VibeType.BRAINSTORMING -> 1f
                VibeType.DEBUGGING -> 0.5f
                VibeType.LEARNING -> 1f
            }
            val rawScore = durationWeight + focusWeight + completionWeight + vibeBonus
            val score = rawScore.coerceIn(0f, 100f).toInt()
            return ProductivityScore(
                score = score,
                focusWeight = focusWeight,
                durationWeight = durationWeight,
                completionWeight = completionWeight,
                moodBonus = vibeBonus
            )
        }
    }
}
