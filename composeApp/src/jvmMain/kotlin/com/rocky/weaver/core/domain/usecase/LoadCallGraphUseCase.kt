package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.CallGraphReport
import com.rocky.weaver.core.domain.repository.ReportRepository

open class LoadCallGraphUseCase(
    private val reportRepository: ReportRepository
) {
    open suspend operator fun invoke(projectPath: String): Result<CallGraphReport, AnalysisError> {
        return reportRepository.getCallGraphReport(projectPath)
    }
}
