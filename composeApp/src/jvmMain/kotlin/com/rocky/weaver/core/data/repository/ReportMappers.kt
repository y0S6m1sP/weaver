package com.rocky.weaver.core.data.repository

import com.rocky.weaver.core.model.DependencyAnalysisStatus
import com.rocky.weaver.core.model.DependencyHealthReport
import com.rocky.weaver.core.model.DependencyHealthSummary
import com.rocky.weaver.core.model.DependencyInfo
import com.rocky.weaver.core.model.PackageIdentity
import com.rocky.weaver.core.model.toDependencyKey
import java.time.Instant

fun DependencyHealthReport.toSummary(fallback: PackageIdentity? = null) = DependencyHealthSummary(
    dependencyKey = packageIdentity.toDependencyKey(),
    group = packageIdentity.group.ifBlank { fallback?.group ?: packageIdentity.group },
    name = packageIdentity.name,
    version = packageIdentity.version,
    purl = packageIdentity.purl ?: fallback?.purl,
    cpe = packageIdentity.cpe ?: fallback?.cpe,
    ecosystem = packageIdentity.ecosystem ?: fallback?.ecosystem,
    bomRef = packageIdentity.bomRef ?: fallback?.bomRef,
    buildSystem = packageIdentity.buildSystem ?: fallback?.buildSystem,
    analysisStatus = DependencyAnalysisStatus.ANALYZED,
    updatedAt = Instant.now().toString(),
    overallScore = overallHealthRating.score,
    detail = this
)

fun DependencyInfo.toPageRow() = DependencyHealthSummary(
    dependencyKey = toDependencyKey(),
    group = group,
    name = name,
    version = version,
    purl = purl,
    cpe = cpe,
    ecosystem = ecosystem,
    bomRef = bomRef,
    buildSystem = buildSystem,
    analysisStatus = DependencyAnalysisStatus.PENDING
)
