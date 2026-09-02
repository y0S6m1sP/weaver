package com.rocky.weaver.core.data.source.libraryhealth

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.sync.Mutex
import java.time.Instant
import java.time.temporal.ChronoUnit


data class ActivitySnapshot(
    val lastUpdate: Instant? = null,
    val releaseTimestamps: Map<String, TimestampEvidence> = emptyMap(),
    val sources: Set<String> = emptySet()
)

data class TimestampEvidence(
    val timestamp: Instant,
    val source: String
)

data class TtfAssessment(val days: Double)

data class MavenPackageMetadata(
    val latestVersion: String? = null,
    val releaseVersion: String? = null,
    val lastUpdatedEvidence: TimestampEvidence? = null
)

data class AnalysisRunContext(
    val osvCache: MutableMap<String, VulnerabilityFetchResult> = mutableMapOf(),
    val nvdCache: MutableMap<String, VulnerabilityFetchResult> = mutableMapOf(),
    val mavenPackageCache: MutableMap<String, MavenPackageMetadata?> = mutableMapOf(),
    val mavenVersionCache: MutableMap<String, TimestampEvidence?> = mutableMapOf(),
    val osvPending: MutableMap<String, Deferred<VulnerabilityFetchResult>> = mutableMapOf(),
    val nvdPending: MutableMap<String, Deferred<VulnerabilityFetchResult>> = mutableMapOf(),
    val mavenPackagePending: MutableMap<String, Deferred<MavenPackageMetadata?>> = mutableMapOf(),
    val mavenVersionPending: MutableMap<String, Deferred<TimestampEvidence?>> = mutableMapOf(),
    val osvMutex: Mutex = Mutex(),
    val nvdMutex: Mutex = Mutex(),
    val mavenPackageMutex: Mutex = Mutex(),
    val mavenVersionMutex: Mutex = Mutex()
)

data class VulnerabilityFetchResult(
    val vulnerabilities: List<VulnerabilityRecord> = emptyList(),
    val sources: List<String> = emptyList()
)

data class VulnerabilityRecord(
    val id: String,
    val aliases: List<String>,
    val source: String,
    val publishedAt: Instant?,
    val fixedVersion: String?
) {
    fun ttfAssessment(releaseTimestamps: Map<String, TimestampEvidence>): TtfAssessment? {
        val published = publishedAt ?: return null
        val fixedEvidence = fixedVersion?.let(releaseTimestamps::get) ?: return null

        return TtfAssessment(
            days = maxOf(0.0, ChronoUnit.DAYS.between(published, fixedEvidence.timestamp).toDouble())
        )
    }
}
