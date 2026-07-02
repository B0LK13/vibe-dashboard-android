package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import com.vibecoding.android.domain.repository.TelemetryRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class GetTelemetrySummaryUseCaseTest {

    private lateinit var repository: TelemetryRepository
    private lateinit var useCase: GetTelemetrySummaryUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetTelemetrySummaryUseCase(repository)
    }

    @Test
    fun `forDate aggregates git commit events`() = runTest {
        val date = LocalDate.of(2026, 7, 2)
        val start = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        coEvery { repository.getEventsInRange(start, end) } returns listOf(
            TelemetryEvent(
                id = "c1",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{\"filesChanged\":2,\"insertions\":10,\"deletions\":3}"
            ),
            TelemetryEvent(
                id = "c2",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{\"filesChanged\":1,\"insertions\":5,\"deletions\":0}"
            )
        )

        val summary = useCase.forDate(date)

        assertEquals(2, summary.commitsToday)
        assertEquals(3, summary.filesChangedToday)
        assertEquals(15, summary.insertionsToday)
        assertEquals(3, summary.deletionsToday)
    }

    @Test
    fun `forDate aggregates mixed event types`() = runTest {
        val date = LocalDate.of(2026, 7, 2)
        val start = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        coEvery { repository.getEventsInRange(start, end) } returns listOf(
            TelemetryEvent(
                id = "commit",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{\"filesChanged\":3,\"insertions\":20,\"deletions\":5}"
            ),
            TelemetryEvent(
                id = "build-ok",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GRADLE,
                type = "gradle.build.succeeded",
                payloadJson = "{}"
            ),
            TelemetryEvent(
                id = "build-fail",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GRADLE,
                type = "gradle.build.failed",
                payloadJson = "{}"
            ),
            TelemetryEvent(
                id = "deploy",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.ADB,
                type = "adb.deploy.succeeded",
                payloadJson = "{}"
            ),
            TelemetryEvent(
                id = "ai",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.AI,
                type = "ai.prompt.detected",
                payloadJson = "{}"
            )
        )

        val summary = useCase.forDate(date)

        assertEquals(1, summary.commitsToday)
        assertEquals(3, summary.filesChangedToday)
        assertEquals(20, summary.insertionsToday)
        assertEquals(5, summary.deletionsToday)
        assertEquals(1, summary.buildsSucceededToday)
        assertEquals(1, summary.buildsFailedToday)
        assertEquals(1, summary.deploysToday)
        assertEquals(1, summary.aiPromptsToday)
    }

    @Test
    fun `forDate defaults empty or malformed payload values to zero`() = runTest {
        val date = LocalDate.of(2026, 7, 2)
        val start = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        coEvery { repository.getEventsInRange(start, end) } returns listOf(
            TelemetryEvent(
                id = "empty",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{}"
            ),
            TelemetryEvent(
                id = "missing",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{\"filesChanged\":1}"
            ),
            TelemetryEvent(
                id = "malformed",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "not-json"
            ),
            TelemetryEvent(
                id = "non-numeric",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{\"filesChanged\":\"two\",\"insertions\":null,\"deletions\":[1,2]}"
            )
        )

        val summary = useCase.forDate(date)

        assertEquals(4, summary.commitsToday)
        assertEquals(1, summary.filesChangedToday)
        assertEquals(0, summary.insertionsToday)
        assertEquals(0, summary.deletionsToday)
    }

    @Test
    fun `forDate counts only events inside the date boundary`() = runTest {
        val date = LocalDate.of(2026, 7, 2)
        val start = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        val allEvents = listOf(
            TelemetryEvent(
                id = "at-start",
                timestamp = Instant.ofEpochMilli(start),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{}"
            ),
            TelemetryEvent(
                id = "before-start",
                timestamp = Instant.ofEpochMilli(start - 1),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{}"
            ),
            TelemetryEvent(
                id = "at-end",
                timestamp = Instant.ofEpochMilli(end),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{}"
            )
        )

        coEvery { repository.getEventsInRange(any(), any()) } answers {
            val s = firstArg<Long>()
            val e = secondArg<Long>()
            allEvents.filter { it.timestamp.toEpochMilli() in s until e }
        }

        val summary = useCase.forDate(date)

        assertEquals(1, summary.commitsToday)
    }
}
