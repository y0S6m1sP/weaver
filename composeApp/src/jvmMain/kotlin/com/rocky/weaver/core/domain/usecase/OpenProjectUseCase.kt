package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.domain.repository.ProjectRepository
import com.rocky.weaver.core.model.Project
import com.rocky.weaver.core.model.ProjectStatus
import java.io.File

class OpenProjectUseCase(
    private val projectRepository: ProjectRepository,
    private val prepareDatabaseUseCase: PrepareDatabaseUseCase
) {
    suspend operator fun invoke(sourcePath: String, javaVersionPath: String? = null) {
        val sourceFile = File(sourcePath)
        if (!sourceFile.exists() || !sourceFile.isDirectory) return

        val projectName = sourceFile.name
        val userHome = System.getProperty("user.home")
        val storageDir = File(userHome, "${AppConstants.APP_NAME}/$projectName")

        val newProject = Project(
            name = projectName,
            sourcePath = sourcePath,
            projectPath = storageDir.absolutePath,
            javaVersionPath = javaVersionPath,
            status = ProjectStatus.INITIALIZING
        )

        val id = projectRepository.addProject(newProject)
        prepareDatabaseUseCase(newProject.copy(id = id))
    }
}
