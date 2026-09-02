package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.repository.ProjectRepository
import com.rocky.weaver.core.model.Project
import kotlinx.coroutines.flow.Flow

class GetProjectsUseCase(
    private val repository: ProjectRepository
) {
    operator fun invoke(): Flow<List<Project>> = repository.getProjects()
}
