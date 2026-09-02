package com.rocky.weaver.core.data.repository

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.database.DependencyHealthSummaryDao
import com.rocky.weaver.core.database.toEntity
import com.rocky.weaver.core.database.VulnerabilityDao
import com.rocky.weaver.core.database.toDomain
import com.rocky.weaver.core.data.util.report.ReportFileLoader
import com.rocky.weaver.core.data.util.sbom.SbomParser
import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.CallGraphReport
import com.rocky.weaver.core.model.DependencyAnalysisStatus
import com.rocky.weaver.core.model.DependencyHealthReport
import com.rocky.weaver.core.model.DependencyHealthSummary
import com.rocky.weaver.core.model.DependencyInfo
import com.rocky.weaver.core.model.toDependencyInfo
import com.rocky.weaver.core.model.toDependencyKey
import com.rocky.weaver.core.model.toPackageIdentity
import com.rocky.weaver.core.model.VulnerabilityReport
import com.rocky.weaver.core.model.deduplicatedByVulnerabilityId
import com.rocky.weaver.core.model.toEntity
import com.rocky.weaver.core.domain.repository.ReachabilityConfigRepository
import com.rocky.weaver.core.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant

class DefaultReportRepository(
    private val vulnerabilityDao: VulnerabilityDao,
    private val dependencyHealthSummaryDao: DependencyHealthSummaryDao,
    private val reachabilityConfigRepository: ReachabilityConfigRepository,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ReportRepository {

    private val fileLoader = ReportFileLoader(json)

    override fun observeDependencyHealthSummaries(projectPath: String): Flow<Result<List<DependencyHealthSummary>, AnalysisError>> {
        return dependencyHealthSummaryDao.observeDependencyHealthSummariesByProject(projectPath)
            .map { rows ->
                Result.Success(rows.map { it.toDomain(json) }) as Result<List<DependencyHealthSummary>, AnalysisError>
            }
            .catch { e ->
                emit(Result.Failure(AnalysisError.ExecutionFailed("Observe Dependency Page", e.message)))
            }
    }

    override suspend fun getCallGraphReport(projectPath: String): Result<CallGraphReport, AnalysisError> =
        withContext(ioDispatcher) {
            try {
                fileLoader.loadCallGraph(projectPath)
            } catch (e: Exception) {
                Result.Failure(AnalysisError.ExecutionFailed("Parse Call Graph", e.message))
            }
        }

    override suspend fun getDependencyTree(projectPath: String): Result<List<DependencyInfo>, AnalysisError> =
        withContext(ioDispatcher) {
            try {
                val file = SbomParser.findSupportedSbom(File(projectPath))
                    ?: return@withContext Result.Failure(
                        AnalysisError.ReportFileNotFound("${AppConstants.Files.BOM_JSON} / ${AppConstants.Files.BOM_XML}")
                    )

                when (val parseResult = SbomParser.parse(file, json)) {
                    is Result.Failure -> parseResult
                    is Result.Success -> Result.Success(parseResult.data.dependencies)
                }
            } catch (e: Exception) {
                Result.Failure(AnalysisError.ExecutionFailed("Parse Dependency Tree", e.message))
            }
        }

    override suspend fun getDependencyHealthSummaries(projectPath: String): Result<List<DependencyHealthSummary>, AnalysisError> =
        withContext(ioDispatcher) {
            try {
                Result.Success(
                    dependencyHealthSummaryDao.getDependencyHealthSummariesByProject(projectPath)
                        .map { it.toDomain(json) }
                )
            } catch (e: Exception) {
                Result.Failure(AnalysisError.ExecutionFailed("Read Dependency Health Summaries", e.message))
            }
        }

    override fun getVulnerabilityReport(projectPath: String): Flow<Result<VulnerabilityReport, AnalysisError>> {
        return vulnerabilityDao.getVulnerabilitiesByProject(projectPath)
            .map { entities ->
                val matches = entities.map { it.toDomain() }
                Result.Success(VulnerabilityReport(matches)) as Result<VulnerabilityReport, AnalysisError>
            }
            .catch { e ->
                emit(Result.Failure(AnalysisError.ExecutionFailed("Read Vulnerability Report DB Pattern", e.message)))
            }
    }

    override suspend fun saveVulnerabilityReport(projectPath: String): Result<Unit, AnalysisError> =
        withContext(ioDispatcher) {
            try {
                val grypeDto = when (val loaded = fileLoader.loadGrypeReport(projectPath)) {
                    is Result.Failure -> return@withContext loaded
                    is Result.Success -> loaded.data
                }
                val domainReport = grypeDto.toDomain().deduplicatedByVulnerabilityId()

                vulnerabilityDao.deleteVulnerabilitiesByProject(projectPath)
                val entities = domainReport.matches.map { match ->
                    val isSupported = reachabilityConfigRepository.hasScript(match.vulnerability.id)
                    match.toEntity(projectPath, isSupported)
                }
                vulnerabilityDao.insertVulnerabilities(entities)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Failure(AnalysisError.ExecutionFailed("Save Vulnerability Report to DB", e.message))
            }
        }

    override suspend fun syncDependencyHealthSummaries(
        projectPath: String,
        forceRefresh: Boolean
    ): Result<Unit, AnalysisError> = withContext(ioDispatcher) {
        try {
            val current = dependencyHealthSummaryDao.getDependencyHealthSummariesByProject(projectPath)
            if (current.isNotEmpty() && !forceRefresh) {
                return@withContext Result.Success(Unit)
            }

            val dependencies = when (val dependencyResult = getDependencyTree(projectPath)) {
                is Result.Failure -> return@withContext dependencyResult
                is Result.Success -> dependencyResult.data
            }

            dependencyHealthSummaryDao.replaceAllDependencyHealthSummaries(
                projectPath,
                dependencies.map { it.toPageRow().toEntity(projectPath, json) }
            )
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(AnalysisError.ExecutionFailed("Sync Dependency Page", e.message))
        }
    }

    override suspend fun setDependencyHealthSummaryLoading(
        projectPath: String,
        dependencyKey: String
    ): Result<Unit, AnalysisError> = withContext(ioDispatcher) {
        try {
            val current = dependencyHealthSummaryDao.getDependencyHealthSummary(projectPath, dependencyKey)
                ?: return@withContext Result.Failure(
                    AnalysisError.ExecutionFailed("Mark Dependency Loading", "Dependency row not found.")
                )

            dependencyHealthSummaryDao.insertDependencyHealthSummary(
                current.copy(
                    analysisStatus = DependencyAnalysisStatus.LOADING.name,
                    analysisError = null,
                    updatedAt = Instant.now().toString()
                )
            )
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(AnalysisError.ExecutionFailed("Mark Dependency Loading", e.message))
        }
    }

    override suspend fun saveDependencyHealthDetail(
        projectPath: String,
        detail: DependencyHealthReport
    ): Result<Unit, AnalysisError> = withContext(ioDispatcher) {
        try {
            val dependencyKey = detail.packageIdentity.toDependencyKey()
            val current = dependencyHealthSummaryDao.getDependencyHealthSummary(projectPath, dependencyKey)
            val summary = detail.toSummary(
                fallback = current?.toDomain(json)?.toDependencyInfo()?.toPackageIdentity()
            ).copy(
                analysisStatus = DependencyAnalysisStatus.ANALYZED,
                analysisError = null,
                updatedAt = Instant.now().toString(),
                detail = detail
            )
            dependencyHealthSummaryDao.insertDependencyHealthSummary(summary.toEntity(projectPath, json))
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(AnalysisError.ExecutionFailed("Save Dependency Detail", e.message))
        }
    }

    override suspend fun setDependencyHealthSummaryFailure(
        projectPath: String,
        dependencyKey: String,
        message: String
    ): Result<Unit, AnalysisError> = withContext(ioDispatcher) {
        try {
            val current = dependencyHealthSummaryDao.getDependencyHealthSummary(projectPath, dependencyKey)
                ?: return@withContext Result.Failure(
                    AnalysisError.ExecutionFailed("Mark Dependency Failure", "Dependency row not found.")
                )

            dependencyHealthSummaryDao.insertDependencyHealthSummary(
                current.copy(
                    analysisStatus = DependencyAnalysisStatus.FAILED.name,
                    analysisError = message,
                    updatedAt = Instant.now().toString()
                )
            )
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(AnalysisError.ExecutionFailed("Mark Dependency Failure", e.message))
        }
    }

    override suspend fun updateReachability(
        projectPath: String,
        vulnId: String,
        artifactName: String,
        level: Int
    ): Result<Unit, AnalysisError> = withContext(ioDispatcher) {
        try {
            vulnerabilityDao.updateReachability(projectPath, vulnId, artifactName, level)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(AnalysisError.ExecutionFailed("Update Reachability DB", e.message))
        }
    }

    override suspend fun deleteProjectData(projectPath: String) = withContext(ioDispatcher) {
        vulnerabilityDao.deleteVulnerabilitiesByProject(projectPath)
        dependencyHealthSummaryDao.deleteDependencyHealthSummariesByProject(projectPath)
    }
}

