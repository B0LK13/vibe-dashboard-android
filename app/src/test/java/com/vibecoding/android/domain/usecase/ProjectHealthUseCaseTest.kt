package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.BuildEvent
import com.vibecoding.android.domain.model.BuildOutcome
import com.vibecoding.android.domain.model.BuildType
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.model.ProjectStatus
import com.vibecoding.android.domain.repository.BuildEventRepository
import com.vibecoding.android.domain.usecase.HealthTrend
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class ProjectHealthUseCaseTest {

    private val useCase = ProjectHealthUseCase(mockk(relaxed = true))

    private val projectA = Project(id = 1L, name = "App A", status = ProjectStatus.ACTIVE)
    private val projectB = Project(id = 2L, name = "App B", status = ProjectStatus.ACTIVE)

    @Test
    fun `empty events produce perfect health`() {
        val summary = useCase.computeHealth(listOf(projectA), emptyList())

        assertEquals(100, summary.overallScore)
        assertEquals(0, summary.totalBuilds)
        assertEquals(1, summary.projectHealth.size)
        assertEquals(100, summary.projectHealth[0].score)
        assertEquals(HealthTrend.STABLE, summary.projectHealth[0].trend)
        assertEquals(null, summary.projectHealth[0].lastBuildOutcome)
    }

    @Test
    fun `health score reflects success rate`() {
        val events = listOf(
            buildEvent(1L, BuildOutcome.SUCCESS),
            buildEvent(1L, BuildOutcome.SUCCESS),
            buildEvent(1L, BuildOutcome.FAILURE)
        )

        val summary = useCase.computeHealth(listOf(projectA), events)

        assertEquals(66, summary.overallScore)
        assertEquals(2, summary.projectHealth[0].successfulBuilds)
        assertEquals(1, summary.projectHealth[0].failedBuilds)
        assertEquals(BuildOutcome.FAILURE, summary.projectHealth[0].lastBuildOutcome)
    }

    @Test
    fun `declining trend detected when failures increase`() {
        val events = listOf(
            buildEvent(1L, BuildOutcome.SUCCESS, createdAt = Instant.now().minus(4, ChronoUnit.DAYS)),
            buildEvent(1L, BuildOutcome.SUCCESS, createdAt = Instant.now().minus(3, ChronoUnit.DAYS)),
            buildEvent(1L, BuildOutcome.FAILURE, createdAt = Instant.now().minus(2, ChronoUnit.DAYS)),
            buildEvent(1L, BuildOutcome.FAILURE, createdAt = Instant.now().minus(1, ChronoUnit.DAYS))
        )

        val summary = useCase.computeHealth(listOf(projectA), events)

        assertEquals(HealthTrend.DECLINING, summary.projectHealth[0].trend)
    }

    @Test
    fun `improving trend detected when failures decrease`() {
        val events = listOf(
            buildEvent(1L, BuildOutcome.FAILURE, createdAt = Instant.now().minus(4, ChronoUnit.DAYS)),
            buildEvent(1L, BuildOutcome.FAILURE, createdAt = Instant.now().minus(3, ChronoUnit.DAYS)),
            buildEvent(1L, BuildOutcome.SUCCESS, createdAt = Instant.now().minus(2, ChronoUnit.DAYS)),
            buildEvent(1L, BuildOutcome.SUCCESS, createdAt = Instant.now().minus(1, ChronoUnit.DAYS))
        )

        val summary = useCase.computeHealth(listOf(projectA), events)

        assertEquals(HealthTrend.IMPROVING, summary.projectHealth[0].trend)
    }

    @Test
    fun `old events outside lookback window are excluded`() {
        val old = buildEvent(1L, BuildOutcome.FAILURE, createdAt = Instant.now().minus(60, ChronoUnit.DAYS))
        val recent = buildEvent(1L, BuildOutcome.SUCCESS, createdAt = Instant.now().minus(5, ChronoUnit.DAYS))

        val summary = useCase.computeHealth(listOf(projectA), listOf(old, recent), lookbackDays = 30)

        assertEquals(100, summary.overallScore)
        assertEquals(1, summary.totalBuilds)
    }

    private fun buildEvent(
        projectId: Long,
        outcome: BuildOutcome,
        createdAt: Instant = Instant.now()
    ) = BuildEvent(
        projectId = projectId,
        outcome = outcome,
        type = BuildType.BUILD,
        durationMs = 0L,
        notes = "",
        createdAt = createdAt
    )
}
