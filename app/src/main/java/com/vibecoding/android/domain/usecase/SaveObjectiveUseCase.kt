package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.repository.ObjectiveRepository
import java.time.Instant
import javax.inject.Inject

class SaveObjectiveUseCase @Inject constructor(
    private val objectiveRepository: ObjectiveRepository
) {

    /**
     * Inserts or updates an objective after validating the title.
     */
    suspend operator fun invoke(objective: Objective): Result<Long> {
        if (objective.title.isBlank()) {
            return Result.failure(IllegalArgumentException("Objective title is required."))
        }

        val now = Instant.now()
        val objectiveToSave = objective.copy(
            title = objective.title.trim(),
            description = objective.description.trim(),
            updatedAt = now
        )

        return runCatching {
            if (objectiveToSave.id == 0L) {
                objectiveRepository.createObjective(objectiveToSave.copy(createdAt = now))
            } else {
                objectiveRepository.updateObjective(objectiveToSave)
                objectiveToSave.id
            }
        }
    }
}
