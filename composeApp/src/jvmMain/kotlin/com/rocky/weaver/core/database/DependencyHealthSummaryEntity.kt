package com.rocky.weaver.core.database

import androidx.room.Entity
import com.rocky.weaver.core.model.BuildSystem
import com.rocky.weaver.core.model.DependencyAnalysisStatus
import com.rocky.weaver.core.model.DependencyHealthSummary
import com.rocky.weaver.core.model.DependencyHealthReport
import com.rocky.weaver.core.model.PackageEcosystem
import kotlinx.serialization.json.Json

@Entity(
    tableName = "dependency_health_summaries",
    primaryKeys = ["projectPath", "dependencyKey"]
)
data class DependencyHealthSummaryEntity(
    val projectPath: String,
    val dependencyKey: String,
    val group: String,
    val name: String,
    val version: String,
    val purl: String? = null,
    val cpe: String? = null,
    val ecosystem: String? = null,
    val bomRef: String? = null,
    val buildSystem: String? = null,
    val analysisStatus: String = DependencyAnalysisStatus.PENDING.name,
    val analysisError: String? = null,
    val updatedAt: String? = null,
    val overallScore: Int? = null,
    val detailJson: String? = null
)

fun DependencyHealthSummaryEntity.toDomain(json: Json) = DependencyHealthSummary(
    dependencyKey = dependencyKey,
    group = group,
    name = name,
    version = version,
    purl = purl,
    cpe = cpe,
    ecosystem = ecosystem?.let(PackageEcosystem::valueOf),
    bomRef = bomRef,
    buildSystem = buildSystem?.let(BuildSystem::valueOf),
    analysisStatus = DependencyAnalysisStatus.valueOf(analysisStatus),
    analysisError = analysisError,
    updatedAt = updatedAt,
    overallScore = overallScore,
    detail = detailJson?.let { json.decodeFromString(DependencyHealthReport.serializer(), it) }
)

fun DependencyHealthSummary.toEntity(projectPath: String, json: Json) = DependencyHealthSummaryEntity(
    projectPath = projectPath,
    dependencyKey = dependencyKey,
    group = group,
    name = name,
    version = version,
    purl = purl,
    cpe = cpe,
    ecosystem = ecosystem?.name,
    bomRef = bomRef,
    buildSystem = buildSystem?.name,
    analysisStatus = analysisStatus.name,
    analysisError = analysisError,
    updatedAt = updatedAt,
    overallScore = overallScore,
    detailJson = detail?.let { json.encodeToString(DependencyHealthReport.serializer(), it) }
)
