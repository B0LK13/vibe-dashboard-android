package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

sealed class ValidationIssue(val message: String) {
    data class OrphanedActiveSession(val sessionId: Long) :
        ValidationIssue("Session $sessionId is still active but appears stale.")

    data class NegativeDuration(val sessionId: Long) :
        ValidationIssue("Session $sessionId has negative duration.")

    data class FutureSession(val sessionId: Long) :
        ValidationIssue("Session $sessionId starts in the future.")
}

class ValidateSessionsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    suspend fun validate(): List<ValidationIssue> {
        val sessions = sessionRepository.getAllSessionsStream().first()
        return validate(sessions)
    }

    fun validate(sessions: List<Session>): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        val now = Instant.now()

        sessions.forEach { session ->
            if (session.startedAt.isAfter(now)) {
                issues.add(ValidationIssue.FutureSession(session.id))
            }

            if (session.endedAt != null) {
                val duration = Duration.between(session.startedAt, session.endedAt)
                if (duration.isNegative) {
                    issues.add(ValidationIssue.NegativeDuration(session.id))
                }
            } else {
                val duration = Duration.between(session.startedAt, now)
                if (duration > Duration.ofHours(24)) {
                    issues.add(ValidationIssue.OrphanedActiveSession(session.id))
                }
            }
        }

        return issues
    }

    suspend fun repair(issues: List<ValidationIssue>) {
        issues.forEach { issue ->
            when (issue) {
                is ValidationIssue.OrphanedActiveSession -> {
                    sessionRepository.getSessionById(issue.sessionId)?.let { session ->
                        val repaired = session.copy(endedAt = session.startedAt.plus(Duration.ofHours(1)))
                        sessionRepository.updateSession(repaired)
                    }
                }
                is ValidationIssue.NegativeDuration -> {
                    sessionRepository.getSessionById(issue.sessionId)?.let { session ->
                        val repaired = session.copy(endedAt = session.startedAt)
                        sessionRepository.updateSession(repaired)
                    }
                }
                is ValidationIssue.FutureSession -> {
                    // Cannot safely repair future sessions; log and skip
                }
            }
        }
    }
}
