package com.rocky.weaver.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import com.rocky.weaver.core.common.AppConstants
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

class KtorRemoteDataClient(
    private val json: Json,
    private val httpClient: HttpClient = defaultHttpClient(json)
) : RemoteDataClient {

    override suspend fun getJson(url: String, headers: Map<String, String>): JsonElement? {
        return getText(url, headers)?.let { payload ->
            runCatching { json.parseToJsonElement(payload) }.getOrNull()
        }
    }

    override suspend fun postJson(url: String, payload: JsonObject, headers: Map<String, String>): JsonElement? {
        println("[HTTP POST] $url")
        println("[HTTP Payload] $payload")
        val response = runCatching {
            httpClient.post(url) {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Accept, ContentType.Application.Json)
                header(HttpHeaders.UserAgent, AppConstants.Network.USER_AGENT)
                headers.forEach { (key, value) -> header(key, value) }
                setBody(payload)
            }
        }.getOrNull() ?: return null

        return if (response.status.value in AppConstants.Network.HTTP_SUCCESS) {
            val body = runCatching { response.bodyAsText() }.getOrNull() ?: return null
            println("[HTTP ${response.status}] $body")
            runCatching { json.parseToJsonElement(body) }.getOrNull()
        } else {
            println("[HTTP ${response.status}] (error, skipped)")
            null
        }
    }

    override suspend fun getText(url: String, headers: Map<String, String>): String? {
        println("[HTTP GET] $url")
        val response = runCatching {
            httpClient.get(url) {
                header(HttpHeaders.Accept, "*/*")
                header(HttpHeaders.UserAgent, AppConstants.Network.USER_AGENT)
                headers.forEach { (key, value) -> header(key, value) }
            }
        }.getOrNull() ?: return null

        return if (response.status.value in AppConstants.Network.HTTP_SUCCESS) {
            val body = response.bodyAsText()
            println("[HTTP ${response.status}] $body")
            body
        } else {
            println("[HTTP ${response.status}] (error, skipped)")
            null
        }
    }
}

private fun defaultHttpClient(json: Json): HttpClient = HttpClient(CIO) {
    followRedirects = true
    install(ContentNegotiation) {
        json(json)
    }
}
