package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.SessionRepository
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

class ValidateSessionsUseCaseTest {

    private val useCase = ValidateSessionsUseCase(mockk<SessionRepository>())

    @Test
    fun `detects negative duration`() {
        val session = Session(
            id = 1L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = Instant.now(),
            endedAt = Instant.now().minusSeconds(60)
        )

        val issues = useCase.validate(listOf(session))

        assertEquals(1, issues.size)
        assertTrue(issues[0] is ValidationIssue.NegativeDuration)
    }

    @Test
    fun `detects orphaned active session`() {
        val session = Session(
            id = 2L,
            vibeType = VibeType.AI_PROMPTING,
            startedAt = Instant.now().minus(Duration.ofHours(25))
        )

        val issues = useCase.validate(listOf(session))

        assertEquals(1, issues.size)
        assertTrue(issues[0] is ValidationIssue.OrphanedActiveSession)
    }

    @Test
    fun `detects future session`() {
        val session = Session(
            id = 3L,
            vibeType = VibeType.BRAINSTORMING,
            startedAt = Instant.now().plusSeconds(3600)
        )

        val issues = useCase.validate(listOf(session))

        assertTrue(issues.any { it is ValidationIssue.FutureSession })
    }

    @Test
    fun `valid session produces no issues`() {
        val session = Session(
            id = 4L,
            vibeType = VibeType.LEARNING,
            startedAt = Instant.now().minusSeconds(3600),
            endedAt = Instant.now()
        )

        val issues = useCase.validate(listOf(session))

        assertTrue(issues.isEmpty())
    }
}
