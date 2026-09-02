package com.rocky.weaver.core.model

import org.apache.maven.artifact.versioning.ComparableVersion

enum class DependencyAnalysisStatus {
    PENDING,
    LOADING,
    ANALYZED,
    FAILED
}

data class DependencyHealthSummary(
    val dependencyKey: String,
    val group: String,
    val name: String,
    val version: String,
    val purl: String? = null,
    val cpe: String? = null,
    val ecosystem: PackageEcosystem? = null,
    val bomRef: String? = null,
    val buildSystem: BuildSystem? = null,
    val analysisStatus: DependencyAnalysisStatus = DependencyAnalysisStatus.PENDING,
    val analysisError: String? = null,
    val updatedAt: String? = null,
    val overallScore: Int? = null,
    val detail: DependencyHealthReport? = null
)

fun PackageIdentity.toDependencyKey(): String =
    purl?.takeIf { it.isNotBlank() }
        ?: bomRef?.takeIf { it.isNotBlank() }
        ?: "${group}:${name}:${version}"

data class GroupedDependency(
    val coordinateKey: String,
    val representative: DependencyHealthSummary,
    val usedVersions: List<String>
)

fun DependencyHealthSummary.coordinateKey(): String = "$group:$name"

fun DependencyHealthSummary.coordinateText(): String =
    if (group.isBlank()) name else "$group:$name"

fun List<DependencyHealthSummary>.groupedByCoordinate(): List<GroupedDependency> =
    groupBy { it.coordinateKey() }
        .map { (coordinateKey, rows) ->
            val usedVersions = rows.map { it.version }
                .distinct()
                .sortedWith(dependencyVersionComparatorDescending())
            val representativeVersion = usedVersions.firstOrNull() ?: rows.first().version
            val representative = rows
                .filter { it.version == representativeVersion }
                .maxWithOrNull(
                    compareBy(
                        { it.representativeStatusPriority() },
                        { it.updatedAt.orEmpty() }
                    )
                )
                ?: rows.first()
            GroupedDependency(
                coordinateKey = coordinateKey,
                representative = representative,
                usedVersions = usedVersions
            )
        }
        .sortedBy { it.representative.coordinateText().lowercase() }

fun List<DependencyHealthSummary>.usedVersionsByCoordinate(): Map<String, List<String>> =
    groupBy { it.coordinateKey() }
        .mapValues { (_, rows) ->
            rows.map { it.version }
                .distinct()
                .sortedWith(dependencyVersionComparatorDescending())
        }

private fun DependencyHealthSummary.representativeStatusPriority(): Int = when {
    detail != null || analysisStatus == DependencyAnalysisStatus.ANALYZED -> 4
    analysisStatus == DependencyAnalysisStatus.LOADING -> 3
    analysisStatus == DependencyAnalysisStatus.FAILED || !analysisError.isNullOrBlank() -> 2
    else -> 1
}

private fun dependencyVersionComparatorDescending(): Comparator<String> =
    Comparator { left, right -> ComparableVersion(right.trim()).compareTo(ComparableVersion(left.trim())) }

fun DependencyHealthSummary.toDependencyInfo() = DependencyInfo(
    group = group,
    name = name,
    version = version,
    purl = purl,
    cpe = cpe,
    ecosystem = ecosystem,
    bomRef = bomRef,
    buildSystem = buildSystem
)
