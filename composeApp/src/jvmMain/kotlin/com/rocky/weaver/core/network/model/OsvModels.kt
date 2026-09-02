package com.rocky.weaver.core.network.model

import java.time.Instant

data class OsvVulnerabilityItem(
    val id: String,
    val aliases: List<String>,
    val published: Instant?,
    val modified: Instant?,
    val fixedVersion: String?
)

data class OsvQueryResult(
    val items: List<OsvVulnerabilityItem>,
    val sources: List<String>
)
