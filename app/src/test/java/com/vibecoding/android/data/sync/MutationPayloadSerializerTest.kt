package com.vibecoding.android.data.sync

import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalPeriod
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.Instant

class MutationPayloadSerializerTest {

    @Test
    fun `serializes and deserializes a Session payload`() {
        val session = Session(
            id = 42L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = Instant.parse("2026-06-29T10:00:00Z"),
            endedAt = Instant.parse("2026-06-29T10:30:00Z"),
            preSessionMood = Mood.FOCUSED,
            postSessionMood = Mood.HIGH_ENERGY,
            tags = listOf("kotlin", "android"),
            notes = "offline mutation test",
            taskCompletionCount = 3,
            productivityScore = ProductivityScore(
                score = 85,
                focusWeight = 25f,
                durationWeight = 30f,
                completionWeight = 7.5f,
                moodBonus = 1f
            )
        )

        val json = MutationPayloadSerializer.gson.toJson(session)
        val restored = MutationPayloadSerializer.gson.fromJson(json, Session::class.java)

        assertEquals(session, restored)
    }

    @Test
    fun `serializes and deserializes a Goal payload`() {
        val goal = Goal(
            id = 7L,
            period = GoalPeriod.DAILY,
            targetDuration = Duration.ofMinutes(90),
            vibeType = VibeType.AI_PROMPTING
        )

        val json = MutationPayloadSerializer.gson.toJson(goal)
        val restored = MutationPayloadSerializer.gson.fromJson(json, Goal::class.java)

        assertEquals(goal, restored)
    }
}
