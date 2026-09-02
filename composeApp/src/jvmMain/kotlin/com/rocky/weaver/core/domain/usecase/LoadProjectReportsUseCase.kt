package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.repository.ReportRepository
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.CallGraphReport
import com.rocky.weaver.core.model.DependencyHealthSummary
import com.rocky.weaver.core.model.VulnerabilityReport
import kotlinx.coroutines.flow.Flow

data class ProjectReports(
    val callGraphReport: Result<CallGraphReport, AnalysisError>,
    val syncResult: Result<Unit, AnalysisError>,
    val dependenciesFlow: Flow<Result<List<DependencyHealthSummary>, AnalysisError>>,
    val vulnerabilityFlow: Flow<Result<VulnerabilityReport, AnalysisError>>
)

open class LoadProjectReportsUseCase(private val repository: ReportRepository) {
    open suspend operator fun invoke(projectPath: String, forceRefresh: Boolean = false): ProjectReports {
        val callGraphReport = repository.getCallGraphReport(projectPath)
        val syncResult = repository.syncDependencyHealthSummaries(projectPath, forceRefresh)
        val dependenciesFlow = repository.observeDependencyHealthSummaries(projectPath)
        val vulnerabilityFlow = repository.getVulnerabilityReport(projectPath)
        return ProjectReports(callGraphReport, syncResult, dependenciesFlow, vulnerabilityFlow)
    }
}
