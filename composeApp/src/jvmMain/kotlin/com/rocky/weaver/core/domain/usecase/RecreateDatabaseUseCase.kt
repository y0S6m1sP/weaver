package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.repository.ProjectRepository
import com.rocky.weaver.core.model.Project
import com.rocky.weaver.core.model.ProjectStatus

class RecreateDatabaseUseCase(
    private val projectRepository: ProjectRepository,
    private val prepareDatabaseUseCase: PrepareDatabaseUseCase
) {
    suspend operator fun invoke(project: Project) {
        projectRepository.updateProject(project.copy(status = ProjectStatus.INITIALIZING))
        prepareDatabaseUseCase(project, forceRecreate = true)
    }
}
