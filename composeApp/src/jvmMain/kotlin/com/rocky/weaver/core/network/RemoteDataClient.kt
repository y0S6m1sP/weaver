package com.rocky.weaver.core.network

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

interface RemoteDataClient {
    suspend fun getJson(url: String, headers: Map<String, String> = emptyMap()): JsonElement?
    suspend fun postJson(url: String, payload: JsonObject, headers: Map<String, String> = emptyMap()): JsonElement?
    suspend fun getText(url: String, headers: Map<String, String> = emptyMap()): String?
}

