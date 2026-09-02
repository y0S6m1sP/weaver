package com.rocky.weaver.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class SarifDto(
    val runs: List<SarifRunDto> = emptyList()
)

@Serializable
data class SarifRunDto(
    val results: List<SarifResultDto> = emptyList()
)

@Serializable
data class SarifResultDto(
    val ruleId: String? = null,
    val message: SarifMessageDto,
    val locations: List<SarifLocationDto> = emptyList()
)

@Serializable
data class SarifMessageDto(
    val text: String
)

@Serializable
data class SarifLocationDto(
    val physicalLocation: SarifPhysicalLocationDto? = null
)

@Serializable
data class SarifPhysicalLocationDto(
    val artifactLocation: SarifArtifactLocationDto? = null,
    val region: SarifRegionDto? = null
)

@Serializable
data class SarifArtifactLocationDto(
    val uri: String? = null
)

@Serializable
data class SarifRegionDto(
    val startLine: Int = 0
)
