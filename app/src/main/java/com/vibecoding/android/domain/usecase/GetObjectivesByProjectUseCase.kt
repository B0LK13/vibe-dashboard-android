package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectiveStatus
import com.vibecoding.android.domain.repository.ObjectiveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetObjectivesByProjectUseCase @Inject constructor(
    private val objectiveRepository: ObjectiveRepository
) {

    /**
     * Returns objectives for [projectId], optionally filtered by [status].
     */
    operator fun invoke(projectId: Long, status: ObjectiveStatus? = null): Flow<List<Objective>> {
        val stream = if (status != null) {
            objectiveRepository.getObjectivesByProjectAndStatusStream(
                projectId = projectId,
                statusOrdinal = status.ordinal
            )
        } else {
            objectiveRepository.getObjectivesByProjectStream(projectId)
        }
        return stream.map { list -> list.sortedByDescending { it.updatedAt } }
    }
}
