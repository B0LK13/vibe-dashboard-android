package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.Project
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    suspend fun createProject(project: Project): Long
    suspend fun updateProject(project: Project)
    suspend fun deleteProject(project: Project)
    suspend fun getProjectById(id: Long): Project?
    fun getAllProjectsStream(): Flow<List<Project>>
    fun getActiveProjectsStream(): Flow<List<Project>>
    suspend fun getMostRecentlyActiveProject(): Project?
}
