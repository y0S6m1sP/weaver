package com.rocky.weaver.core.network.api

import com.rocky.weaver.core.network.RemoteDataClient
import com.rocky.weaver.core.network.model.OsvQueryResult
import com.rocky.weaver.core.network.model.OsvVulnerabilityItem
import com.rocky.weaver.core.network.util.jsonArray
import com.rocky.weaver.core.network.util.nestedObject
import com.rocky.weaver.core.network.util.urlEncode
import com.rocky.weaver.core.util.parseTimestamp
import com.rocky.weaver.core.network.util.string
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

class OsvApiClient(
    private val remoteDataClient: RemoteDataClient
) {
    suspend fun query(payload: JsonObject): kotlinx.serialization.json.JsonElement? {
        return remoteDataClient.postJson(
            url = "https://api.osv.dev/v1/query",
            payload = payload
        )
    }

    suspend fun fetchAffectedMavenGroupIds(vulnId: String): List<String> {
        val json = remoteDataClient.getJson(
            "https://api.osv.dev/v1/vulns/${urlEncode(vulnId)}"
        ) ?: return emptyList()
        return json.jsonObject
            .jsonArray("affected")
            .mapNotNull { affected ->
                val pkg = affected.jsonObject.nestedObject("package") ?: return@mapNotNull null
                if (pkg.string("ecosystem") != "Maven") return@mapNotNull null
                pkg.string("name").split(":").firstOrNull()?.takeIf { it.isNotBlank() }
            }
            .distinct()
    }

    suspend fun queryAll(basePayload: JsonObject): OsvQueryResult {
        val items = mutableListOf<OsvVulnerabilityItem>()
        var pageToken: String? = null

        while (true) {
            val requestPayload = buildJsonObject {
                basePayload.forEach { (key, value) -> put(key, value) }
                if (!pageToken.isNullOrBlank()) put("page_token", pageToken)
            }
            val response = query(requestPayload)?.jsonObject ?: break

            response.jsonArray("vulns").forEach { element ->
                val item = element.jsonObject
                val aliases = item.jsonArray("aliases").mapNotNull { (it as? JsonPrimitive)?.content }
                val fixedVersion = item.jsonArray("affected")
                    .filter { affected ->
                        affected.jsonObject.nestedObject("package")?.string("ecosystem") == "Maven"
                    }
                    .flatMap { affected -> affected.jsonObject.jsonArray("ranges") }
                    .firstNotNullOfOrNull { range ->
                        range.jsonObject.jsonArray("events")
                            .firstNotNullOfOrNull { event -> event.jsonObject.string("fixed").ifBlank { null } }
                    }
                items += OsvVulnerabilityItem(
                    id = item.string("id"),
                    aliases = aliases,
                    published = parseTimestamp(item.string("published")),
                    modified = parseTimestamp(item.string("modified")),
                    fixedVersion = fixedVersion
                )
            }

            pageToken = response.string("next_page_token").ifBlank { null }
            if (pageToken == null) break
        }

        return OsvQueryResult(
            items = items,
            sources = if (items.isEmpty()) emptyList() else listOf("OSV")
        )
    }
}
