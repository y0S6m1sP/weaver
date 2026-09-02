package com.rocky.weaver.core.domain.repository

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.DependencyHealthReport
import com.rocky.weaver.core.model.DependencyInfo

interface LibraryHealthRepository {
    suspend fun analyzeDependency(
        projectPath: String,
        dependency: DependencyInfo
    ): Result<DependencyHealthReport, AnalysisError>
}
