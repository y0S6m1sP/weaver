package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.repository.HomeRepository
import com.rocky.weaver.core.domain.repository.ProjectRepository
import com.rocky.weaver.core.domain.result.isSuccess
import com.rocky.weaver.core.model.Project
import com.rocky.weaver.core.model.ProjectStatus
import com.rocky.weaver.core.model.ToolType

class PrepareDatabaseUseCase(
    private val projectRepository: ProjectRepository,
    private val homeRepository: HomeRepository,
    private val getToolPathUseCase: GetToolPathUseCase
) {
    suspend operator fun invoke(project: Project, forceRecreate: Boolean = false) {
        val isReady = homeRepository.checkDatabaseExists(project.projectPath)

        if (!forceRecreate && isReady) {
            projectRepository.updateProject(project.copy(status = ProjectStatus.READY))
            return
        }

        projectRepository.updateProject(project.copy(status = ProjectStatus.CREATING_DB))

        val cliPath = getToolPathUseCase(ToolType.CODEQL)
        val result = homeRepository.createCodeQLDatabase(
            cliPath = cliPath,
            projectPath = project.projectPath,
            sourcePath = project.sourcePath,
            javaHome = project.javaVersionPath
        )

        if (result.isSuccess()) {
            projectRepository.updateProject(project.copy(status = ProjectStatus.READY))
        } else {
            projectRepository.updateProject(project.copy(status = ProjectStatus.ERROR))
        }
    }
}
