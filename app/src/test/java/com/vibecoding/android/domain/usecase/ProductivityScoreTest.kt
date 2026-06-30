package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.VibeType
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductivityScoreTest {

    @Test
    fun `high energy deep work session yields high score`() {
        val score = ProductivityScore.calculate(
            durationMinutes = 120,
            moodEnergy = Mood.HIGH_ENERGY.energyLevel,
            taskCompletionCount = 5,
            vibeType = VibeType.DEEP_WORK
        )

        assertTrue(score.score in 65..100)
    }

    @Test
    fun `short frustrated debugging session yields lower score`() {
        val score = ProductivityScore.calculate(
            durationMinutes = 15,
            moodEnergy = Mood.FRUSTRATED.energyLevel,
            taskCompletionCount = 0,
            vibeType = VibeType.DEBUGGING
        )

        assertTrue(score.score in 0..40)
    }
}
