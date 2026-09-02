package com.rocky.weaver.core.data.source.libraryhealth

import com.rocky.weaver.core.data.util.libraryhealth.cachedNullableAsync
import com.rocky.weaver.core.util.parseTimestamp
import com.rocky.weaver.core.model.DependencyInfo
import com.rocky.weaver.core.model.PackageEcosystem
import com.rocky.weaver.core.network.api.MavenCentralApiClient
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.time.Instant

private fun DependencyInfo.versionedKey() = "${group}:${name}:${version}"
private fun mavenCoordinateKey(group: String, artifact: String, version: String) = "$group:$artifact:$version"

class ActivityCollector(
    private val mavenCentralApiClient: MavenCentralApiClient
) {
    suspend fun fetch(
        dependency: DependencyInfo,
        requestedVersions: Set<String>,
        runContext: AnalysisRunContext
    ): ActivitySnapshot {
        val registrySnapshot = fetchRegistrySnapshot(dependency, requestedVersions, runContext)
        return ActivitySnapshot(
            lastUpdate = registrySnapshot.lastUpdate,
            releaseTimestamps = registrySnapshot.releaseTimestamps,
            sources = registrySnapshot.sources
        )
    }

    private suspend fun fetchRegistrySnapshot(
        dependency: DependencyInfo,
        requestedVersions: Set<String>,
        runContext: AnalysisRunContext
    ): ActivitySnapshot {
        return when (dependency.ecosystem) {
            PackageEcosystem.MAVEN -> fetchMavenSnapshot(dependency, requestedVersions, runContext)
            null -> ActivitySnapshot()
        }
    }

    private suspend fun fetchMavenSnapshot(
        dependency: DependencyInfo,
        requestedVersions: Set<String>,
        runContext: AnalysisRunContext
    ): ActivitySnapshot {
        if (dependency.group.isBlank() || dependency.name.isBlank()) return ActivitySnapshot()
        val packageKey = "${dependency.group}:${dependency.name}"
        val metadata = cachedNullableAsync(runContext.mavenPackageMutex, runContext.mavenPackagePending, runContext.mavenPackageCache, packageKey) {
            fetchMavenPackageMetadata(dependency)
        } ?: return ActivitySnapshot()

        val latestVersion = metadata.latestVersion ?: metadata.releaseVersion

        // ttf per-version lookup for fixed versions from OSV
        val essentialVersions = requestedVersions.filter { it.isNotBlank() }.distinct()
        val essentialTimestamps = essentialVersions.associateWithNotNull { version ->
            fetchMavenVersionTimestamp(
                group = dependency.group,
                artifact = dependency.name,
                version = version,
                runContext = runContext
            )
        }

        val latestVersionEvidence = latestVersion?.let {
            essentialTimestamps[it] ?: fetchMavenVersionTimestamp(dependency.group, dependency.name, it, runContext)
        }
        val lastUpdateEvidence = listOfNotNull(
            latestVersionEvidence,
            metadata.lastUpdatedEvidence
        ).maxByOrNull { it.timestamp }

        return buildMavenActivitySnapshot(
            latestVersionEvidence = latestVersionEvidence,
            lastUpdateEvidence = lastUpdateEvidence,
            releaseTimestamps = essentialTimestamps,
            metadata = metadata
        )
    }

    private fun buildMavenActivitySnapshot(
        latestVersionEvidence: TimestampEvidence?,
        lastUpdateEvidence: TimestampEvidence?,
        releaseTimestamps: Map<String, TimestampEvidence>,
        metadata: MavenPackageMetadata
    ): ActivitySnapshot = ActivitySnapshot(
        lastUpdate = lastUpdateEvidence?.timestamp,
        releaseTimestamps = releaseTimestamps,
        sources = buildMavenSources(metadata, latestVersionEvidence, releaseTimestamps)
    )

    private fun buildMavenSources(
        metadata: MavenPackageMetadata,
        latestVersionEvidence: TimestampEvidence?,
        releaseTimestamps: Map<String, TimestampEvidence>
    ): Set<String> = buildSet {
        if (metadata.lastUpdatedEvidence != null) add(metadata.lastUpdatedEvidence.source)
        if (latestVersionEvidence != null) add(latestVersionEvidence.source)
        addAll(releaseTimestamps.values.map { it.source })
    }

    private suspend fun fetchMavenPackageMetadata(dependency: DependencyInfo): MavenPackageMetadata? {
        val info = mavenCentralApiClient.fetchPackageInfo(dependency.group, dependency.name) ?: return null
        val lastUpdated = parseTimestamp(info.lastUpdatedRaw)
            ?.let { TimestampEvidence(it, "maven-central-metadata") }
        return MavenPackageMetadata(
            latestVersion = info.latestVersion,
            releaseVersion = info.releaseVersion,
            lastUpdatedEvidence = lastUpdated
        )
    }

    private suspend fun fetchMavenVersionTimestamp(
        group: String,
        artifact: String,
        version: String,
        runContext: AnalysisRunContext
    ): TimestampEvidence? {
        val cacheKey = mavenCoordinateKey(group, artifact, version)
        return cachedNullableAsync(runContext.mavenVersionMutex, runContext.mavenVersionPending, runContext.mavenVersionCache, cacheKey) {
            mavenCentralApiClient.fetchGavTimestampMillis(group, artifact, version)
                ?.let { Instant.ofEpochMilli(it) }
                ?.let { TimestampEvidence(it, "maven-central-gav") }
        }
    }

}

private suspend fun <K, V : Any> Iterable<K>.associateWithNotNull(transform: suspend (K) -> V?): Map<K, V> =
    coroutineScope {
        map { key -> async { key to transform(key) } }
            .awaitAll()
            .mapNotNull { (key, value) -> value?.let { key to it } }
            .toMap()
    }
