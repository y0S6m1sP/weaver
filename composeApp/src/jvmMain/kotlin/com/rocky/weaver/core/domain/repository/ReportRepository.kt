package com.rocky.weaver.core.domain.repository

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.CallGraphReport
import com.rocky.weaver.core.model.DependencyHealthSummary
import com.rocky.weaver.core.model.DependencyHealthReport
import com.rocky.weaver.core.model.DependencyInfo
import com.rocky.weaver.core.model.VulnerabilityReport
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    suspend fun getCallGraphReport(projectPath: String): Result<CallGraphReport, AnalysisError>
    suspend fun getDependencyTree(projectPath: String): Result<List<DependencyInfo>, AnalysisError>
    fun observeDependencyHealthSummaries(projectPath: String): Flow<Result<List<DependencyHealthSummary>, AnalysisError>>
    suspend fun getDependencyHealthSummaries(projectPath: String): Result<List<DependencyHealthSummary>, AnalysisError>
    fun getVulnerabilityReport(projectPath: String): Flow<Result<VulnerabilityReport, AnalysisError>>
    suspend fun saveVulnerabilityReport(projectPath: String): Result<Unit, AnalysisError>
    suspend fun syncDependencyHealthSummaries(projectPath: String, forceRefresh: Boolean = false): Result<Unit, AnalysisError>
    suspend fun setDependencyHealthSummaryLoading(projectPath: String, dependencyKey: String): Result<Unit, AnalysisError>
    suspend fun saveDependencyHealthDetail(projectPath: String, detail: DependencyHealthReport): Result<Unit, AnalysisError>
    suspend fun setDependencyHealthSummaryFailure(projectPath: String, dependencyKey: String, message: String): Result<Unit, AnalysisError>
    suspend fun updateReachability(projectPath: String, vulnId: String, artifactName: String, level: Int): Result<Unit, AnalysisError>
    suspend fun deleteProjectData(projectPath: String)
}
