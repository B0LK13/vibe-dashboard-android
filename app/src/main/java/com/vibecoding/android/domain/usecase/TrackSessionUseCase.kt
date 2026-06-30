package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.SessionRepository
import java.time.Instant
import javax.inject.Inject

class TrackSessionUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    suspend fun startSession(
        vibeType: VibeType,
        preSessionMood: Mood? = null,
        tags: List<String> = emptyList(),
        notes: String = ""
    ): Session {
        val session = Session(
            vibeType = vibeType,
            startedAt = Instant.now(),
            preSessionMood = preSessionMood,
            tags = tags,
            notes = notes
        )
        val id = sessionRepository.createSession(session)
        return session.copy(id = id)
    }

    suspend fun endSession(
        session: Session,
        postSessionMood: Mood? = null,
        completedTasks: Int = 0
    ): Session {
        val endedAt = Instant.now()
        val durationMinutes = java.time.Duration.between(session.startedAt, endedAt).toMinutes()
        val moodEnergy = (postSessionMood ?: session.preSessionMood)?.energyLevel ?: 3
        val score = ProductivityScore.calculate(
            durationMinutes = durationMinutes,
            moodEnergy = moodEnergy,
            taskCompletionCount = completedTasks,
            vibeType = session.vibeType
        )

        val updated = session.copy(
            endedAt = endedAt,
            postSessionMood = postSessionMood,
            taskCompletionCount = completedTasks,
            productivityScore = score
        )
        sessionRepository.updateSession(updated)
        return updated
    }
}
