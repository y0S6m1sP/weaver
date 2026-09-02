package com.rocky.weaver.core.network.model

import com.rocky.weaver.core.model.Vulnerability
import com.rocky.weaver.core.model.VulnerabilityArtifact
import com.rocky.weaver.core.model.VulnerabilityMatch
import com.rocky.weaver.core.model.VulnerabilityReport
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GrypeDto(
    val matches: List<GrypeMatchDto> = emptyList()
) {
    fun toDomain(): VulnerabilityReport {
        return VulnerabilityReport(matches = matches.map { it.toDomain() })
    }
}

@Serializable
data class GrypeMatchDto(
    val vulnerability: GrypeVulnerabilityDto,
    val artifact: GrypeArtifactDto
) {
    fun toDomain(): VulnerabilityMatch {
        val cvssScore = vulnerability.cvss
            .mapNotNull { it.metrics?.baseScore }
            .maxOrNull() ?: 0.0
        return VulnerabilityMatch(
            vulnerability = Vulnerability(
                id = vulnerability.id,
                severity = vulnerability.severity,
                description = vulnerability.description,
                cvssScore = cvssScore
            ),
            artifact = VulnerabilityArtifact(
                name = artifact.name,
                version = artifact.version,
                type = artifact.type
            )
        )
    }
}

@Serializable
data class GrypeVulnerabilityDto(
    val id: String = "",
    val severity: String = "",
    val description: String = "",
    val cvss: List<GrypeCvssDto> = emptyList()
)

@Serializable
data class GrypeCvssDto(
    val version: String = "",
    val vector: String = "",
    val metrics: GrypeCvssMetricsDto? = null
)

@Serializable
data class GrypeCvssMetricsDto(
    val baseScore: Double = 0.0,
    val exploitabilityScore: Double? = null,
    val impactScore: Double? = null
)

@Serializable
data class GrypeArtifactDto(
    val name: String = "",
    val version: String = "",
    val type: String = ""
)
