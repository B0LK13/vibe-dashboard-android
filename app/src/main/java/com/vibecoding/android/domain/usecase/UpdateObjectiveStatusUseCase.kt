package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectiveStatus
import com.vibecoding.android.domain.repository.ObjectiveRepository
import java.time.Instant
import javax.inject.Inject

class UpdateObjectiveStatusUseCase @Inject constructor(
    private val objectiveRepository: ObjectiveRepository
) {

    suspend operator fun invoke(objective: Objective, newStatus: ObjectiveStatus): Result<Unit> {
        val completedAt = if (newStatus == ObjectiveStatus.DONE) {
            objective.completedAt ?: Instant.now()
        } else {
            null
        }

        val updated = objective.copy(
            status = newStatus,
            completedAt = completedAt,
            updatedAt = Instant.now()
        )

        return runCatching {
            objectiveRepository.updateObjective(updated)
        }
    }
}
