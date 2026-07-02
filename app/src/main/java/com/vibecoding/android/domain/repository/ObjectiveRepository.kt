package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.Objective
import kotlinx.coroutines.flow.Flow

interface ObjectiveRepository {
    suspend fun createObjective(objective: Objective): Long
    suspend fun updateObjective(objective: Objective)
    suspend fun deleteObjective(objective: Objective)
    suspend fun getObjectiveById(id: Long): Objective?
    fun getAllObjectivesStream(): Flow<List<Objective>>
    fun getObjectivesByProjectStream(projectId: Long): Flow<List<Objective>>
    fun getObjectivesByStatusStream(statusOrdinal: Int): Flow<List<Objective>>
    fun getObjectivesByProjectAndStatusStream(projectId: Long, statusOrdinal: Int): Flow<List<Objective>>
    suspend fun countObjectivesByProjectAndStatus(projectId: Long, statusOrdinal: Int): Int
    suspend fun searchObjectives(query: String): List<Objective>
}
