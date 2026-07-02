package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.repository.ObjectiveRepository
import javax.inject.Inject

class DeleteObjectiveUseCase @Inject constructor(
    private val objectiveRepository: ObjectiveRepository
) {

    suspend operator fun invoke(objective: Objective): Result<Unit> {
        return runCatching {
            objectiveRepository.deleteObjective(objective)
        }
    }
}
