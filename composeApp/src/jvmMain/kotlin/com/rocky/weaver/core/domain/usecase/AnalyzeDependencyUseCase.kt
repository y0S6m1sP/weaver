package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.repository.LibraryHealthRepository
import com.rocky.weaver.core.domain.repository.ReportRepository
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.domain.result.map
import com.rocky.weaver.core.domain.result.onFailure
import com.rocky.weaver.core.domain.result.onSuccess
import com.rocky.weaver.core.model.DependencyInfo

open class AnalyzeDependencyUseCase(
    private val libraryHealthRepository: LibraryHealthRepository,
    private val reportRepository: ReportRepository
) {
    open suspend operator fun invoke(
        projectPath: String,
        dependencyKey: String,
        dependency: DependencyInfo
    ): Result<Unit, AnalysisError> {
        reportRepository.setDependencyHealthSummaryLoading(projectPath, dependencyKey)

        return libraryHealthRepository.analyzeDependency(projectPath, dependency)
            .onSuccess { detail -> reportRepository.saveDependencyHealthDetail(projectPath, detail) }
            .onFailure { error -> reportRepository.setDependencyHealthSummaryFailure(projectPath, dependencyKey, error.message) }
            .map { }
    }
}
