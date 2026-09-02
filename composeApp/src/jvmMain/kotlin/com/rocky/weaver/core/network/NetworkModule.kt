package com.rocky.weaver.core.network

import com.rocky.weaver.core.network.api.MavenCentralApiClient
import com.rocky.weaver.core.network.api.NvdApiClient
import com.rocky.weaver.core.network.api.OsvApiClient
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {
    single { Json { ignoreUnknownKeys = true } }
    single<RemoteDataClient> { KtorRemoteDataClient(get()) }
    single { OsvApiClient(get()) }
    single { NvdApiClient(get()) }
    single { MavenCentralApiClient(get()) }
}
