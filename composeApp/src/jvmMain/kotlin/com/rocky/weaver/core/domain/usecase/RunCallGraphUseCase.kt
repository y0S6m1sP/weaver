package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.repository.WorkspaceRepository
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.ToolType

open class RunCallGraphUseCase(
    private val workspaceRepository: WorkspaceRepository,
    private val getToolPathUseCase: GetToolPathUseCase
) {
    open suspend operator fun invoke(projectPath: String): Result<String, AnalysisError> {
        val cliPath = getToolPathUseCase(ToolType.CODEQL)
        return workspaceRepository.generateCallGraph(cliPath = cliPath, projectPath = projectPath)
    }
}
