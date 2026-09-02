package com.rocky.weaver.core.network.api

import com.rocky.weaver.core.network.RemoteDataClient
import com.rocky.weaver.core.network.model.MavenPackageInfo
import com.rocky.weaver.core.network.util.jsonArray
import com.rocky.weaver.core.network.util.long
import com.rocky.weaver.core.network.util.nestedObject
import com.rocky.weaver.core.network.util.string
import com.rocky.weaver.core.network.util.urlEncode
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject

class MavenCentralApiClient(
    private val remoteDataClient: RemoteDataClient
) {
    suspend fun fetchMetadata(group: String, artifact: String): String? {
        return remoteDataClient.getText(
            "https://repo1.maven.org/maven2/${group.replace('.', '/')}/$artifact/maven-metadata.xml"
        )
    }

    suspend fun fetchGav(group: String, artifact: String, version: String): JsonElement? {
        val query = urlEncode("""g:"$group" AND a:"$artifact" AND v:"$version"""")
        return remoteDataClient.getJson(
            url = "https://search.maven.org/solrsearch/select?q=$query&core=gav&rows=1&wt=json"
        )
    }

    suspend fun fetchPackageInfo(group: String, artifact: String): MavenPackageInfo? {
        val xml = fetchMetadata(group, artifact) ?: return null
        return MavenPackageInfo(
            latestVersion = xmlTag(xml, "latest"),
            releaseVersion = xmlTag(xml, "release"),
            lastUpdatedRaw = xmlTag(xml, "lastUpdated")
        )
    }

    suspend fun fetchGaVersionTimestamps(group: String, artifact: String, rows: Int): Map<String, Long> {
        val query = urlEncode("""g:"$group" AND a:"$artifact"""")
        val json = remoteDataClient.getJson(
            url = "https://search.maven.org/solrsearch/select?q=$query&core=gav&rows=$rows&wt=json"
        ) ?: return emptyMap()
        return json.jsonObject
            .nestedObject("response")
            ?.jsonArray("docs")
            ?.mapNotNull { doc ->
                val version = doc.jsonObject.string("v").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val timestamp = doc.jsonObject.long("timestamp") ?: return@mapNotNull null
                version to timestamp
            }
            ?.toMap()
            ?: emptyMap()
    }

    suspend fun fetchGavTimestampMillis(group: String, artifact: String, version: String): Long? {
        return fetchGav(group, artifact, version)
            ?.jsonObject
            ?.nestedObject("response")
            ?.jsonArray("docs")
            ?.firstOrNull()
            ?.jsonObject
            ?.long("timestamp")
    }

}

private fun encodePath(value: String): String =
    value.split('/').joinToString("/") { urlEncode(it) }

private fun xmlTag(xml: String, tagName: String): String? {
    val match = Regex("<$tagName>(.*?)</$tagName>").find(xml) ?: return null
    return match.groupValues[1].trim().ifBlank { null }
}
