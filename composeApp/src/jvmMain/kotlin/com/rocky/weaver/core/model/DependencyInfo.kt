package com.rocky.weaver.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class PackageEcosystem {
    MAVEN
}

@Serializable
enum class BuildSystem {
    GRADLE,
    MAVEN
}

@Serializable
data class DependencyInfo(
    val group: String,
    val name: String,
    val version: String,
    val purl: String? = null,
    val cpe: String? = null,
    val ecosystem: PackageEcosystem? = null,
    val bomRef: String? = null,
    val buildSystem: BuildSystem? = null
)

fun DependencyInfo.toDependencyKey(): String =
    purl?.takeIf { it.isNotBlank() }
        ?: bomRef?.takeIf { it.isNotBlank() }
        ?: "${group}:${name}:${version}"
