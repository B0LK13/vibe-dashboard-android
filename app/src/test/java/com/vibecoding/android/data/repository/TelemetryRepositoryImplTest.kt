package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.TelemetryEventDao
import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

class TelemetryRepositoryImplTest {

    private lateinit var dao: TelemetryEventDao
    private lateinit var repository: TelemetryRepositoryImpl

    @Before
    fun setup() {
        dao = mockk(relaxed = true)
        repository = TelemetryRepositoryImpl(dao)
    }

    @Test
    fun `logEvent inserts mapped entity`() = runTest {
        val event = TelemetryEvent(
            id = "ev-1",
            timestamp = Instant.ofEpochMilli(1000),
            source = TelemetrySource.GIT,
            type = "git.commit.created",
            title = "fix bug"
        )

        repository.logEvent(event)

        coVerify { dao.insert(match { it.id == "ev-1" && it.source == "GIT" }) }
    }

    @Test
    fun `logEvents inserts mapped entities`() = runTest {
        val events = listOf(
            TelemetryEvent(
                id = "ev-1",
                timestamp = Instant.ofEpochMilli(1000),
                source = TelemetrySource.GIT,
                type = "git.commit.created"
            ),
            TelemetryEvent(
                id = "ev-2",
                timestamp = Instant.ofEpochMilli(2000),
                source = TelemetrySource.AI,
                type = "ai.prompt.sent"
            )
        )

        repository.logEvents(events)

        coVerify { dao.insertAll(match { it.size == 2 && it[0].id == "ev-1" && it[1].id == "ev-2" }) }
    }

    @Test
    fun `eventExists returns true when count is positive`() = runTest {
        coEvery { dao.countById("ev-1") } returns 1

        assertTrue(repository.eventExists("ev-1"))
    }

    @Test
    fun `eventExists returns false when count is zero`() = runTest {
        coEvery { dao.countById("ev-1") } returns 0

        assertEquals(false, repository.eventExists("ev-1"))
    }
}
