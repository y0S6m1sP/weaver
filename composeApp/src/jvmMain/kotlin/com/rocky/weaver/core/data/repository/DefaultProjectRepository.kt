package com.rocky.weaver.core.data.repository

import com.rocky.weaver.core.database.ProjectDao
import com.rocky.weaver.core.database.toDomain
import com.rocky.weaver.core.database.toEntity
import com.rocky.weaver.core.domain.repository.ProjectRepository
import com.rocky.weaver.core.model.Project
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DefaultProjectRepository(
    private val projectDao: ProjectDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ProjectRepository {
    override fun getProjects(): Flow<List<Project>> =
        projectDao.getAllProjects().map { list -> list.map { it.toDomain() } }

    override suspend fun addProject(project: Project): Long =
        projectDao.insertProject(project.toEntity())

    override suspend fun updateProject(project: Project) =
        projectDao.updateProject(project.toEntity())

    override suspend fun deleteProject(project: Project) =
        projectDao.deleteProject(project.toEntity())

    override suspend fun deleteProjectData(projectPath: String) = withContext(ioDispatcher) {
        val storageDir = java.io.File(projectPath)
        if (storageDir.exists()) {
            storageDir.deleteRecursively()
        }
    }
}
