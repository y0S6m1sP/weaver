package com.rocky.weaver.core.network.api

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.network.RemoteDataClient
import com.rocky.weaver.core.network.model.NvdCveItem
import com.rocky.weaver.core.network.util.int
import com.rocky.weaver.core.network.util.jsonArray
import com.rocky.weaver.core.network.util.nestedObject
import com.rocky.weaver.core.util.parseTimestamp
import com.rocky.weaver.core.network.util.string
import com.rocky.weaver.core.network.util.urlEncode
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject

class NvdApiClient(
    private val remoteDataClient: RemoteDataClient
) {
    suspend fun queryCves(
        cpe: String,
        startIndex: Int,
        pageSize: Int,
        headers: Map<String, String>
    ): JsonElement? {
        return remoteDataClient.getJson(
            url = "https://services.nvd.nist.gov/rest/json/cves/2.0?cpeName=${
                urlEncode(cpe)
            }&resultsPerPage=$pageSize&startIndex=$startIndex",
            headers = headers
        )
    }

    suspend fun queryAllCves(cpe: String, headers: Map<String, String>): List<NvdCveItem> {
        val items = mutableListOf<NvdCveItem>()
        var startIndex = 0
        val pageSize = AppConstants.Network.NVD_PAGE_SIZE

        while (true) {
            val response = queryCves(cpe, startIndex, pageSize, headers)?.jsonObject ?: break
            val vulns = response.jsonArray("vulnerabilities")
            if (vulns.isEmpty()) break

            vulns.forEach { wrapper ->
                val cve = wrapper.jsonObject.nestedObject("cve") ?: return@forEach
                items += NvdCveItem(
                    id = cve.string("id"),
                    published = parseTimestamp(cve.string("published")),
                    lastModified = parseTimestamp(cve.string("lastModified"))
                )
            }

            startIndex += vulns.size
            if (startIndex >= response.int("totalResults")) break
        }

        return items
    }
}
