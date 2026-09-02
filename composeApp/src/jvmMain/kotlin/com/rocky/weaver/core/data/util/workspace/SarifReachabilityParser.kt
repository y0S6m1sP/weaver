package com.rocky.weaver.core.data.util.workspace

import com.rocky.weaver.core.network.model.SarifDto
import kotlinx.serialization.json.Json

object SarifReachabilityParser {

    fun parse(sarifContent: String, vulnToGhsa: Map<String, String>, json: Json): List<String> {
        val sarifDto = json.decodeFromString(SarifDto.serializer(), sarifContent)
        val foundVulnIds = mutableSetOf<String>()
        sarifDto.runs.forEach { run ->
            run.results.forEach { res ->
                res.ruleId?.let { ruleId ->
                    val ghsaFromRule = extractGhsaFromRuleId(ruleId)
                    vulnToGhsa.entries
                        .firstOrNull { it.value.equals(ghsaFromRule, ignoreCase = true) }
                        ?.key
                        ?.let { foundVulnIds.add(it) }
                }
            }
        }
        return foundVulnIds.toList()
    }

    // ruleId format: java/reachability/ghsa-jfh8-c2jp-5v3q
    private fun extractGhsaFromRuleId(ruleId: String): String =
        ruleId.substringAfterLast("/")
            .uppercase()
            .let { if (it.startsWith("GHSA-")) it else "GHSA-$it" }
}
