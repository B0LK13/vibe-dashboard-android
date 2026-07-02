package com.vibecoding.android.domain.model

import android.os.SystemClock
import java.time.Instant
import java.time.Duration

/**
 * A Vibe Coding session tracked by the user.
 */
data class Session(
    val id: Long = 0L,
    val vibeType: VibeType,
    val startedAt: Instant,
    val endedAt: Instant? = null,
    val preSessionMood: Mood? = null,
    val postSessionMood: Mood? = null,
    val tags: List<String> = emptyList(),
    val notes: String = "",
    val taskCompletionCount: Int = 0,
    val productivityScore: ProductivityScore? = null,
    val projectId: Long? = null,
    val startedAtMonotonicMs: Long = 0L,
    val lastResumeAtMonotonicMs: Long = 0L,
    val elapsedBeforePauseMs: Long = 0L,
    val isPaused: Boolean = false,
    /**
     * Duration calculated from the monotonic clock when the session ended.
     * Non-zero values take precedence over wall-clock duration for ended sessions.
     * This field is not persisted directly; active sessions compute duration live.
     */
    val durationMs: Long = 0L
) {
    val duration: Duration
        get() {
            if (endedAt != null) {
                if (durationMs > 0L) {
                    return Duration.ofMillis(durationMs)
                }
                return Duration.between(startedAt, endedAt)
            }
            val monotonicBase = startedAtMonotonicMs.coerceAtLeast(0L)
            if (monotonicBase > 0L && lastResumeAtMonotonicMs > 0L) {
                val nowMonotonic = SystemClock.elapsedRealtime()
                val running = if (isPaused) 0L else (nowMonotonic - lastResumeAtMonotonicMs).coerceAtLeast(0L)
                return Duration.ofMillis(elapsedBeforePauseMs.coerceAtLeast(0L) + running)
            }
            return Duration.between(startedAt, Instant.now())
        }

    val isActive: Boolean
        get() = endedAt == null
}
