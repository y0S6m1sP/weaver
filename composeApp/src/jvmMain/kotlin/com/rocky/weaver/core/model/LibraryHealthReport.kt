package com.rocky.weaver.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SbomFormat {
    CYCLONEDX,
    SPDX
}

@Serializable
enum class RiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

@Serializable
data class SbomDocument(
    val format: SbomFormat,
    val dependencies: List<DependencyInfo>
)

@Serializable
data class DependencyHealthReport(
    @SerialName("package_identity")
    val packageIdentity: PackageIdentity,
    @SerialName("vector_1_security_response")
    val vector1SecurityResponse: Vector1SecurityResponse,
    @SerialName("vector_2_activity_status")
    val vector2ActivityStatus: Vector2ActivityStatus,
    @SerialName("vector_3_vulnerability_prediction")
    val vector3VulnerabilityPrediction: Vector3VulnerabilityPrediction,
    @SerialName("vector_4_exposure_risk")
    val vector4ExposureRisk: Vector4ExposureRisk,
    @SerialName("overall_health_rating")
    val overallHealthRating: OverallHealthRating
)

@Serializable
data class Vector4ExposureRisk(
    @SerialName("worst_vuln_id")
    val worstVulnId: String? = null,
    @SerialName("worst_effective_risk")
    val worstEffectiveRisk: Double?,
    @SerialName("worst_cvss_score")
    val worstCvssScore: Double?,
    @SerialName("highest_reachability_level")
    val highestReachabilityLevel: Int?,
    @SerialName("exposure_score")
    val exposureScore: Int
)

@Serializable
data class PackageIdentity(
    val name: String,
    val version: String,
    val purl: String? = null,
    val cpe: String? = null,
    val ecosystem: PackageEcosystem? = null,
    @SerialName("build_system")
    val buildSystem: BuildSystem? = null,
    val group: String = "",
    @SerialName("bom_ref")
    val bomRef: String? = null
)

@Serializable
data class Vector1SecurityResponse(
    @SerialName("total_known_vulnerabilities")
    val totalKnownVulnerabilities: Int,
    @SerialName("average_ttf_days")
    val averageTtfDays: Double? = null,
    @SerialName("response_score")
    val responseScore: Int,
    @SerialName("vulnerability_sources")
    val vulnerabilitySources: List<String> = emptyList()
)

@Serializable
data class Vector2ActivityStatus(
    @SerialName("last_update_timestamp")
    val lastUpdateTimestamp: String? = null,
    @SerialName("activity_score")
    val activityScore: Int,
)

@Serializable
data class Vector3VulnerabilityPrediction(
    @SerialName("known_vulnerabilities")
    val knownVulnerabilities: Int,
    @SerialName("forecast_next_month")
    val forecastNextMonth: Double,
    @SerialName("prediction_score")
    val predictionScore: Int,
    @SerialName("smoothed_demand")
    val smoothedDemand: Double = 0.0,
    @SerialName("smoothed_interval_months")
    val smoothedIntervalMonths: Double = 0.0,
    @SerialName("observed_event_count")
    val observedEventCount: Int = 0,
    @SerialName("history_months")
    val historyMonths: Int = 0
)

@Serializable
data class OverallHealthRating(
    val score: Int,
    @SerialName("risk_level")
    val riskLevel: RiskLevel
)

fun DependencyInfo.toPackageIdentity() = PackageIdentity(
    name = name,
    version = version,
    purl = purl,
    cpe = cpe,
    ecosystem = ecosystem,
    buildSystem = buildSystem,
    group = group,
    bomRef = bomRef
)
