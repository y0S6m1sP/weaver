package com.rocky.weaver.core.data.repository

import com.rocky.weaver.core.data.util.libraryhealth.*
import com.rocky.weaver.core.data.source.libraryhealth.*
import com.rocky.weaver.core.database.VulnerabilityDao
import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.repository.LibraryHealthRepository
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.*
import com.rocky.weaver.core.network.KtorRemoteDataClient
import com.rocky.weaver.core.network.RemoteDataClient
import com.rocky.weaver.core.network.api.MavenCentralApiClient
import com.rocky.weaver.core.network.api.NvdApiClient
import com.rocky.weaver.core.network.api.OsvApiClient
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Clock
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import kotlin.math.round

class DefaultLibraryHealthRepository(
    private val json: Json,
    private val vulnerabilityDao: VulnerabilityDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.systemUTC(),
    private val remoteDataClient: RemoteDataClient = KtorRemoteDataClient(json),
    osvApiClient: OsvApiClient = OsvApiClient(remoteDataClient),
    nvdApiClient: NvdApiClient = NvdApiClient(remoteDataClient),
    mavenCentralApiClient: MavenCentralApiClient = MavenCentralApiClient(remoteDataClient)
) : LibraryHealthRepository {

    private val vulnerabilityCollector = VulnerabilityCollector(osvApiClient, nvdApiClient)
    private val activityCollector = ActivityCollector(mavenCentralApiClient)

    override suspend fun analyzeDependency(
        projectPath: String,
        dependency: DependencyInfo
    ): Result<DependencyHealthReport, AnalysisError> = withContext(ioDispatcher) {
        try {
            val projectDir = File(projectPath)
            val resolvedBuildSystem = dependency.buildSystem ?: detectBuildSystem(projectDir)
            val runContext = AnalysisRunContext()
            Result.Success(
                buildDependencyHealthReport(
                    dependency = dependency.copy(buildSystem = resolvedBuildSystem),
                    projectPath = projectPath,
                    runContext = runContext
                )
            )
        } catch (e: Exception) {
            Result.Failure(AnalysisError.ExecutionFailed("Library Health Detail", e.message))
        }
    }

    private fun detectBuildSystem(projectDir: File): BuildSystem? {
        return when {
            File(projectDir, "build.gradle.kts").exists() || File(
                projectDir,
                "build.gradle"
            ).exists() -> BuildSystem.GRADLE

            File(projectDir, "pom.xml").exists() -> BuildSystem.MAVEN
            else -> null
        }
    }

    private suspend fun buildDependencyHealthReport(
        dependency: DependencyInfo,
        projectPath: String,
        runContext: AnalysisRunContext
    ): DependencyHealthReport {
        val osvResponse = vulnerabilityCollector.fetchOsv(dependency, runContext)
        val fixedVersions = osvResponse.vulnerabilities.mapNotNull { it.fixedVersion }.toSet()
        val (activity, nvdResponse) = coroutineScope {
            val activityDeferred = async { activityCollector.fetch(dependency, fixedVersions, runContext) }
            val nvdDeferred = async { vulnerabilityCollector.fetchNvd(dependency, runContext) }
            activityDeferred.await() to nvdDeferred.await()
        }
        val vulnerabilities = vulnerabilityCollector.deduplicate(osvResponse.vulnerabilities + nvdResponse.vulnerabilities)

        val averageTtfDays = calculateAverageTtf(vulnerabilities, activity.releaseTimestamps)
        val vector1 = buildVector1(vulnerabilities, averageTtfDays, osvResponse.sources, nvdResponse.sources)
        val vector2 = buildVector2(activity)
        val vector3 = buildVector3(vulnerabilities)
        val vector4 = buildVector4(projectPath, dependency.name)
        val overallScore = LibraryHealthScoring.scoreOverall(
            vector1.responseScore, vector2.activityScore, vector3.predictionScore, vector4.exposureScore
        )

        return DependencyHealthReport(
            packageIdentity = dependency.toPackageIdentity(),
            vector1SecurityResponse = vector1,
            vector2ActivityStatus = vector2,
            vector3VulnerabilityPrediction = vector3,
            vector4ExposureRisk = vector4,
            overallHealthRating = OverallHealthRating(score = overallScore.score, riskLevel = overallScore.riskLevel)
        )
    }

    private suspend fun buildVector4(projectPath: String, artifactName: String): Vector4ExposureRisk {
        val entities = vulnerabilityDao.getVulnerabilitiesByArtifact(projectPath, artifactName)
        val worst = entities.maxByOrNull { vuln ->
            (vuln.cvssScore / 10.0) * reachabilityWeight(vuln.reachabilityLevel)
        }
        val worstRisk = worst?.let { (it.cvssScore / 10.0) * reachabilityWeight(it.reachabilityLevel) }
        return Vector4ExposureRisk(
            worstVulnId = worst?.vulnerabilityId,
            worstEffectiveRisk = worstRisk?.rounded(4),
            worstCvssScore = worst?.cvssScore,
            highestReachabilityLevel = worst?.reachabilityLevel,
            exposureScore = LibraryHealthScoring.scoreVector4(worstRisk)
        )
    }

    private fun reachabilityWeight(level: Int): Double = when (level) {
        3 -> 1.0
        2 -> 0.6
        else -> 0.2
    }

    private fun calculateAverageTtf(
        vulnerabilities: List<VulnerabilityRecord>,
        releaseTimestamps: Map<String, TimestampEvidence>
    ): Double? {
        val assessments = vulnerabilities.mapNotNull { vuln ->
            val ttf = vuln.ttfAssessment(releaseTimestamps) ?: return@mapNotNull null
            println("[V1 TTF] ${vuln.id}: published=${vuln.publishedAt}, fixedVer=${vuln.fixedVersion}, TTF=${ttf.days.toInt()}d")
            ttf
        }
        val avg = assessments.map { it.days }.takeIf { it.isNotEmpty() }?.average()?.rounded(2)
        println("[V1 TTF] average=${avg ?: "N/A"}d from ${assessments.size}/${vulnerabilities.size} vulns")
        return avg
    }

    private fun buildVector1(
        vulnerabilities: List<VulnerabilityRecord>,
        averageTtfDays: Double?,
        osvSources: List<String>,
        nvdSources: List<String>
    ): Vector1SecurityResponse {
        val score = LibraryHealthScoring.scoreVector1(averageTtfDays)
        return Vector1SecurityResponse(
            totalKnownVulnerabilities = vulnerabilities.size,
            averageTtfDays = averageTtfDays,
            responseScore = score,
            vulnerabilitySources = (osvSources + nvdSources).distinct()
        )
    }

    private fun buildVector2(
        activity: ActivitySnapshot
    ): Vector2ActivityStatus {
        val monthsSinceUpdate = activity.lastUpdate
            ?.let { ChronoUnit.MONTHS.between(YearMonth.from(it.atOffset(ZoneOffset.UTC)), YearMonth.now(clock)) }
            ?.coerceAtLeast(0)
        val score = LibraryHealthScoring.scoreVector2(monthsSinceUpdate)
        return Vector2ActivityStatus(
            lastUpdateTimestamp = activity.lastUpdate?.toString(),
            activityScore = score
        )
    }

    private fun buildVector3(
        vulnerabilities: List<VulnerabilityRecord>
    ): Vector3VulnerabilityPrediction {
        val forecast = CrostonForecast.from(vulnerabilities.mapNotNull { it.publishedAt }, clock)
        val score = LibraryHealthScoring.scoreVector3(forecast.forecastNextMonth)
        return Vector3VulnerabilityPrediction(
            knownVulnerabilities = vulnerabilities.size,
            forecastNextMonth = forecast.forecastNextMonth.rounded(4),
            predictionScore = score,
            smoothedDemand = forecast.smoothedDemand.rounded(4),
            smoothedIntervalMonths = forecast.smoothedIntervalMonths.rounded(4),
            observedEventCount = forecast.observedEventCount,
            historyMonths = forecast.historyMonths
        )
    }

}

private fun Double.rounded(scale: Int): Double {
    val factor = 10.0.pow(scale)
    return round(this * factor) / factor
}

private fun Double.pow(exponent: Int): Double =
    Math.pow(this, exponent.toDouble())
