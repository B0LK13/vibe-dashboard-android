package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectiveStatus
import com.vibecoding.android.domain.repository.ObjectiveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Summary of objectives for a project or across all projects.
 */
data class ObjectiveSummary(
    val total: Int,
    val byStatus: Map<ObjectiveStatus, Int>,
    val completionPercentage: Float
) {
    val doneCount: Int
        get() = byStatus[ObjectiveStatus.DONE] ?: 0

    val inProgressCount: Int
        get() = byStatus[ObjectiveStatus.IN_PROGRESS] ?: 0

    val blockedCount: Int
        get() = byStatus[ObjectiveStatus.BLOCKED] ?: 0

    val notStartedCount: Int
        get() = byStatus[ObjectiveStatus.NOT_STARTED] ?: 0
}

class GetProjectObjectiveSummaryUseCase @Inject constructor(
    private val objectiveRepository: ObjectiveRepository
) {

    /**
     * Returns a live summary for a single project.
     */
    operator fun invoke(projectId: Long): Flow<ObjectiveSummary> {
        return objectiveRepository.getObjectivesByProjectStream(projectId).map { compute(it) }
    }

    /**
     * Returns a live summary across all projects.
     */
    operator fun invoke(): Flow<ObjectiveSummary> {
        return objectiveRepository.getAllObjectivesStream().map { compute(it) }
    }

    /**
     * Computes a summary from the provided objectives.
     */
    fun compute(objectives: List<Objective>): ObjectiveSummary {
        val total = objectives.size
        val byStatus = ObjectiveStatus.entries.associateWith { status ->
            objectives.count { it.status == status }
        }
        val completionPercentage = if (total == 0) {
            0f
        } else {
            (byStatus.getOrDefault(ObjectiveStatus.DONE, 0).toFloat() / total.toFloat())
                .coerceIn(0f, 1f)
        }
        return ObjectiveSummary(
            total = total,
            byStatus = byStatus,
            completionPercentage = completionPercentage
        )
    }
}
