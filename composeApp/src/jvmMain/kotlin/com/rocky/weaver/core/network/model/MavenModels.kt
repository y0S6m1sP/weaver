package com.rocky.weaver.core.network.model

data class MavenPackageInfo(
    val latestVersion: String?,
    val releaseVersion: String?,
    val lastUpdatedRaw: String?
)
