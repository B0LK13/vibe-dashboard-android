package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.BuildEvent
import com.vibecoding.android.domain.model.BuildOutcome
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.repository.BuildEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * A health snapshot for a single project.
 */
data class ProjectHealth(
    val project: Project,
    val score: Int, // 0-100
    val trend: HealthTrend,
    val totalBuilds: Int,
    val successfulBuilds: Int,
    val failedBuilds: Int,
    val lastBuildOutcome: BuildOutcome?
)

enum class HealthTrend {
    IMPROVING,
    STABLE,
    DECLINING
}

/**
 * Overall build health across all projects.
 */
data class BuildHealthSummary(
    val overallScore: Int,
    val projectHealth: List<ProjectHealth>,
    val totalBuilds: Int,
    val failedBuilds: Int
)

class ProjectHealthUseCase @Inject constructor(
    private val buildEventRepository: BuildEventRepository
) {

    /**
     * Returns a live summary of build health across all projects.
     */
    operator fun invoke(
        projects: List<Project>,
        lookbackDays: Int = 30
    ): Flow<BuildHealthSummary> {
        return buildEventRepository.getAllBuildEventsStream().map { events ->
            computeHealth(projects, events, lookbackDays)
        }
    }

    /**
     * Computes health from the provided projects and events, filtering events to the last [lookbackDays] days.
     */
    fun computeHealth(
        projects: List<Project>,
        events: List<BuildEvent>,
        lookbackDays: Int = 30
    ): BuildHealthSummary {
        val cutoff = Instant.now().minus(lookbackDays.toLong(), ChronoUnit.DAYS)
        val recent = events.filter { it.createdAt.isAfter(cutoff) || it.createdAt == cutoff }

        val eventsByProject = recent.groupBy { it.projectId }
        val projectHealth = projects.map { project ->
            val projectEvents = eventsByProject[project.id] ?: emptyList()
            computeProjectHealth(project, projectEvents)
        }

        val totalBuilds = recent.size
        val failedBuilds = recent.count { it.outcome == BuildOutcome.FAILURE }
        val overallScore = if (projectHealth.isEmpty()) {
            100
        } else {
            projectHealth.map { it.score }.average().toInt().coerceIn(0, 100)
        }

        return BuildHealthSummary(
            overallScore = overallScore,
            projectHealth = projectHealth.sortedByDescending { it.score },
            totalBuilds = totalBuilds,
            failedBuilds = failedBuilds
        )
    }

    private fun computeProjectHealth(
        project: Project,
        events: List<BuildEvent>
    ): ProjectHealth {
        if (events.isEmpty()) {
            return ProjectHealth(
                project = project,
                score = 100,
                trend = HealthTrend.STABLE,
                totalBuilds = 0,
                successfulBuilds = 0,
                failedBuilds = 0,
                lastBuildOutcome = null
            )
        }

        val sorted = events.sortedBy { it.createdAt }
        val successfulBuilds = events.count { it.outcome == BuildOutcome.SUCCESS }
        val failedBuilds = events.count { it.outcome == BuildOutcome.FAILURE }
        val totalBuilds = events.size

        val score = ((successfulBuilds.toFloat() / totalBuilds.toFloat()) * 100).toInt()
            .coerceIn(0, 100)

        val trend = computeTrend(sorted)
        val lastBuildOutcome = sorted.lastOrNull()?.outcome

        return ProjectHealth(
            project = project,
            score = score,
            trend = trend,
            totalBuilds = totalBuilds,
            successfulBuilds = successfulBuilds,
            failedBuilds = failedBuilds,
            lastBuildOutcome = lastBuildOutcome
        )
    }

    private fun computeTrend(events: List<BuildEvent>): HealthTrend {
        if (events.size < 2) return HealthTrend.STABLE
        val midpoint = events.size / 2
        val firstHalf = events.take(midpoint)
        val secondHalf = events.drop(midpoint)

        val firstFailureRate = firstHalf.count { it.outcome == BuildOutcome.FAILURE }.toFloat() / firstHalf.size.coerceAtLeast(1)
        val secondFailureRate = secondHalf.count { it.outcome == BuildOutcome.FAILURE }.toFloat() / secondHalf.size.coerceAtLeast(1)

        return when {
            secondFailureRate < firstFailureRate -> HealthTrend.IMPROVING
            secondFailureRate > firstFailureRate -> HealthTrend.DECLINING
            else -> HealthTrend.STABLE
        }
    }
}
