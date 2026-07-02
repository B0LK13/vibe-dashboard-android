package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import com.vibecoding.android.domain.repository.TelemetryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

class LogTelemetryEventUseCaseTest {

    private lateinit var repository: TelemetryRepository
    private lateinit var useCase: LogTelemetryEventUseCase

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        useCase = LogTelemetryEventUseCase(repository)
    }

    @Test
    fun `invoke logs new event and returns true`() = runTest {
        val event = TelemetryEvent(
            id = "ev-1",
            timestamp = Instant.now(),
            source = TelemetrySource.GIT,
            type = "git.commit.created"
        )
        coEvery { repository.eventExists("ev-1") } returns false

        val result = useCase.invoke(event)

        assertTrue(result)
        coVerify { repository.logEvent(event) }
    }

    @Test
    fun `invoke skips duplicate event and returns false`() = runTest {
        val event = TelemetryEvent(
            id = "ev-1",
            timestamp = Instant.now(),
            source = TelemetrySource.GIT,
            type = "git.commit.created"
        )
        coEvery { repository.eventExists("ev-1") } returns true

        val result = useCase.invoke(event)

        assertFalse(result)
        coVerify(exactly = 0) { repository.logEvent(any()) }
    }

    @Test
    fun `invokeAll filters duplicates and returns count`() = runTest {
        val events = listOf(
            TelemetryEvent("ev-1", Instant.now(), TelemetrySource.GIT, "git.commit.created"),
            TelemetryEvent("ev-2", Instant.now(), TelemetrySource.GIT, "git.commit.created")
        )
        coEvery { repository.eventExists("ev-1") } returns true
        coEvery { repository.eventExists("ev-2") } returns false

        assertEquals(1, useCase.invokeAll(events))
        coVerify { repository.logEvents(listOf(events[1])) }
    }
}
