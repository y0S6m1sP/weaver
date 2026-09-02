package com.rocky.weaver.core.domain.repository

interface ReachabilityConfigRepository {
    suspend fun hasScript(vulnId: String): Boolean
    suspend fun getAffectedMavenPackages(vulnId: String): List<String>
}
