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
}
