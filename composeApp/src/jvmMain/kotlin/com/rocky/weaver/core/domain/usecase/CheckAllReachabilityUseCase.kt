package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.repository.ReachabilityConfigRepository
import com.rocky.weaver.core.domain.repository.ReportRepository
import com.rocky.weaver.core.domain.repository.WorkspaceRepository
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.CallGraphReport
import com.rocky.weaver.core.model.ToolType
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first

open class CheckAllReachabilityUseCase(
    private val workspaceRepository: WorkspaceRepository,
    private val reportRepository: ReportRepository,
    private val reachabilityConfigRepository: ReachabilityConfigRepository,
    private val getToolPathUseCase: GetToolPathUseCase
) {
    open suspend operator fun invoke(
        projectPath: String,
        callGraphReport: CallGraphReport?
    ): Result<Unit, AnalysisError> {
        val reportResult = reportRepository.getVulnerabilityReport(projectPath).first()
        val matches = (reportResult as? Result.Success)?.data?.matches ?: emptyList()
        if (matches.isEmpty()) return Result.Success(Unit)

        val vulnToGhsa = matches
            .filter { reachabilityConfigRepository.hasScript(it.vulnerability.id) }
            .associate { it.vulnerability.id to it.vulnerability.id }

        val reachedVulnIds: Set<String> = if (vulnToGhsa.isNotEmpty()) {
            val cliPath = getToolPathUseCase(ToolType.CODEQL)
            val analyzeResult = workspaceRepository.checkCodeQlReachabilityBatch(
                cliPath = cliPath,
                projectPath = projectPath,
                vulnToGhsa = vulnToGhsa
            )
            if (analyzeResult is Result.Failure) return analyzeResult
            (analyzeResult as Result.Success).data.toSet()
        } else {
            emptySet()
        }

        val vulnPackagesMap: Map<String, List<String>> = coroutineScope {
            matches.distinctBy { it.vulnerability.id }.map { match ->
                async { match.vulnerability.id to reachabilityConfigRepository.getAffectedMavenPackages(match.vulnerability.id) }
            }.awaitAll().toMap()
        }

        for (match in matches) {
            val vulnId = match.vulnerability.id
            val packages = vulnPackagesMap[vulnId] ?: emptyList()
            val level = assessReachabilityLevel(vulnId, reachedVulnIds, callGraphReport, packages)
            reportRepository.updateReachability(projectPath, vulnId, match.artifact.name, level)
        }

        return Result.Success(Unit)
    }

    private fun assessReachabilityLevel(
        vulnId: String,
        reachedVulnIds: Set<String>,
        callGraphReport: CallGraphReport?,
        packages: List<String>
    ): Int {
        if (vulnId in reachedVulnIds) return 3
        if (callGraphReport != null && packages.isNotEmpty()) {
            val inCallGraph = callGraphReport.relationships.any { rel ->
                packages.any { pkg -> rel.callee.startsWith("$pkg.") }
            }
            if (inCallGraph) return 2
        }
        return 1
    }
}
