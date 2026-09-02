package com.rocky.weaver.core.domain.repository

import com.rocky.weaver.core.model.Project
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun getProjects(): Flow<List<Project>>
    suspend fun addProject(project: Project): Long
    suspend fun updateProject(project: Project)
    suspend fun deleteProject(project: Project)
    suspend fun deleteProjectData(projectPath: String)
}
