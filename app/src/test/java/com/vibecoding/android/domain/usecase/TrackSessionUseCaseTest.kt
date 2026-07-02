package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.SessionRepository
import com.vibecoding.android.domain.util.MonotonicClock
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

class TrackSessionUseCaseTest {

    private lateinit var sessionRepository: SessionRepository
    private val fakeMonotonicClock = FakeMonotonicClock()
    private lateinit var useCase: TrackSessionUseCase

    @Before
    fun setup() {
        sessionRepository = mockk()
        useCase = TrackSessionUseCase(sessionRepository, fakeMonotonicClock)
    }

    @Test
    fun `startSession records monotonic timestamps`() = runTest {
        fakeMonotonicClock.now = 1_000_000L
        coEvery { sessionRepository.createSession(any()) } returns 42L

        val session = useCase.startSession(VibeType.DEEP_WORK)

        assertEquals(42L, session.id)
        assertEquals(VibeType.DEEP_WORK, session.vibeType)
        assertEquals(1_000_000L, session.startedAtMonotonicMs)
        assertEquals(1_000_000L, session.lastResumeAtMonotonicMs)
        coVerify { sessionRepository.createSession(session.copy(id = 0L)) }
    }

    @Test
    fun `endSession calculates duration from monotonic clock`() = runTest {
        fakeMonotonicClock.now = 1_000_000L
        coEvery { sessionRepository.createSession(any()) } returns 1L
        val session = useCase.startSession(VibeType.DEEP_WORK)

        fakeMonotonicClock.now = 1_123_456L // 123.456s later
        coEvery { sessionRepository.updateSession(any()) } returns Unit

        val finished = useCase.endSession(session)

        assertEquals(123_456L, finished.durationMs)
        assertTrue(finished.endedAt!!.isAfter(session.startedAt))
    }

    @Test
    fun `endSession ignores wall clock jumps when monotonic timestamps are present`() = runTest {
        fakeMonotonicClock.now = 1_000_000L
        coEvery { sessionRepository.createSession(any()) } returns 1L
        val session = useCase.startSession(VibeType.DEEP_WORK)

        // Simulate wall-clock jump backward by setting startedAt in the future,
        // but monotonic clock advances normally.
        val sessionWithFutureWallClock = session.copy(startedAt = Instant.now().plusSeconds(3600))
        fakeMonotonicClock.now = 1_060_000L // 60s later
        coEvery { sessionRepository.updateSession(any()) } returns Unit

        val finished = useCase.endSession(sessionWithFutureWallClock)

        assertEquals(60_000L, finished.durationMs)
    }

    @Test
    fun `endSession adds elapsed before pause to running time`() = runTest {
        val session = Session(
            id = 1L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = Instant.now().minusSeconds(300),
            startedAtMonotonicMs = 1_000_000L,
            lastResumeAtMonotonicMs = 1_100_000L,
            elapsedBeforePauseMs = 50_000L,
            isPaused = false
        )
        fakeMonotonicClock.now = 1_160_000L // 60s since last resume
        coEvery { sessionRepository.updateSession(any()) } returns Unit

        val finished = useCase.endSession(session)

        assertEquals(110_000L, finished.durationMs)
    }

    @Test
    fun `endSession handles paused session`() = runTest {
        val session = Session(
            id = 1L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = Instant.now().minusSeconds(300),
            startedAtMonotonicMs = 1_000_000L,
            lastResumeAtMonotonicMs = 1_100_000L,
            elapsedBeforePauseMs = 50_000L,
            isPaused = true
        )
        fakeMonotonicClock.now = 1_200_000L
        coEvery { sessionRepository.updateSession(any()) } returns Unit

        val finished = useCase.endSession(session)

        assertEquals(50_000L, finished.durationMs)
    }

    @Test
    fun `endSession falls back to wall clock when monotonic timestamps are missing`() = runTest {
        val startedAt = Instant.now().minusSeconds(90)
        val session = Session(
            id = 1L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = startedAt,
            startedAtMonotonicMs = 0L,
            lastResumeAtMonotonicMs = 0L
        )
        fakeMonotonicClock.now = 999_999L
        coEvery { sessionRepository.updateSession(any()) } returns Unit

        val finished = useCase.endSession(session)

        assertTrue(finished.durationMs >= 80_000L)
    }

    @Test
    fun `endSession never returns negative duration`() = runTest {
        val session = Session(
            id = 1L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = Instant.now(),
            startedAtMonotonicMs = 1_000_000L,
            lastResumeAtMonotonicMs = 1_100_000L,
            elapsedBeforePauseMs = 0L,
            isPaused = false
        )
        fakeMonotonicClock.now = 1_000_000L // monotonic clock went backward
        coEvery { sessionRepository.updateSession(any()) } returns Unit

        val finished = useCase.endSession(session)

        assertEquals(0L, finished.durationMs)
    }

    @Test
    fun `endSession includes mood and completed tasks`() = runTest {
        fakeMonotonicClock.now = 1_000_000L
        coEvery { sessionRepository.createSession(any()) } returns 1L
        val session = useCase.startSession(VibeType.AI_PROMPTING, preSessionMood = Mood.FOCUSED)

        fakeMonotonicClock.now = 1_100_000L
        coEvery { sessionRepository.updateSession(any()) } returns Unit

        val finished = useCase.endSession(session, postSessionMood = Mood.FLOW_STATE, completedTasks = 3)

        assertEquals(Mood.FLOW_STATE, finished.postSessionMood)
        assertEquals(3, finished.taskCompletionCount)
        assertTrue(finished.productivityScore!!.score > 0)
    }

    private class FakeMonotonicClock : MonotonicClock {
        var now = 1_000_000L
        override fun nowMs(): Long = now
    }
}
