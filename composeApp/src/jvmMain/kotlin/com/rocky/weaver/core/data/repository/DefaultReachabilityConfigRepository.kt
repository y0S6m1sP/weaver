package com.rocky.weaver.core.data.repository

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.domain.repository.ReachabilityConfigRepository
import com.rocky.weaver.core.network.api.OsvApiClient
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class DefaultReachabilityConfigRepository(
    private val osvApiClient: OsvApiClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ReachabilityConfigRepository {

    private val packagesCache = mutableMapOf<String, List<String>>()

    override suspend fun hasScript(vulnId: String): Boolean =
        javaClass.classLoader
            .getResourceAsStream("${AppConstants.Scripts.REACHABILITY_SCRIPTS_RESOURCE_DIR}/$vulnId.ql") != null

    override suspend fun getAffectedMavenPackages(vulnId: String): List<String> {
        packagesCache[vulnId]?.let { return it }
        return osvApiClient.fetchAffectedMavenGroupIds(vulnId)
            .also { packagesCache[vulnId] = it }
    }
}
