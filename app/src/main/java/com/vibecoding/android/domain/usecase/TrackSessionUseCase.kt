package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.SessionRepository
import com.vibecoding.android.domain.util.MonotonicClock
import java.time.Instant
import javax.inject.Inject

class TrackSessionUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val monotonicClock: MonotonicClock
) {
    suspend fun startSession(
        vibeType: VibeType,
        preSessionMood: Mood? = null,
        tags: List<String> = emptyList(),
        notes: String = "",
        projectId: Long? = null
    ): Session {
        val monotonicNow = monotonicClock.nowMs()
        val session = Session(
            vibeType = vibeType,
            startedAt = Instant.now(),
            preSessionMood = preSessionMood,
            tags = tags,
            notes = notes,
            projectId = projectId,
            startedAtMonotonicMs = monotonicNow,
            lastResumeAtMonotonicMs = monotonicNow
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
        val monotonicNow = monotonicClock.nowMs()
        val durationMs = when {
            session.startedAtMonotonicMs > 0L && session.lastResumeAtMonotonicMs > 0L -> {
                val running = if (session.isPaused) 0L else (monotonicNow - session.lastResumeAtMonotonicMs).coerceAtLeast(0L)
                session.elapsedBeforePauseMs.coerceAtLeast(0L) + running
            }
            else -> java.time.Duration.between(session.startedAt, endedAt).toMillis()
        }
        val durationMinutes = java.time.Duration.ofMillis(durationMs).toMinutes()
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
            productivityScore = score,
            durationMs = durationMs.coerceAtLeast(0L)
        )
        sessionRepository.updateSession(updated)
        return updated
    }
}
