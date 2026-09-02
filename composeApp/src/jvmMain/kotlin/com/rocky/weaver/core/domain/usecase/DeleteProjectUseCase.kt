package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.repository.ProjectRepository
import com.rocky.weaver.core.domain.repository.ReportRepository
import com.rocky.weaver.core.model.Project

class DeleteProjectUseCase(
    private val projectRepository: ProjectRepository,
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(project: Project) {
        reportRepository.deleteProjectData(project.projectPath)
        projectRepository.deleteProjectData(project.projectPath)
        projectRepository.deleteProject(project)
    }
}
