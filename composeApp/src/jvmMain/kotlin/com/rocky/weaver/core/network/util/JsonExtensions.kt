package com.rocky.weaver.core.network.util

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import java.net.URLEncoder

fun JsonObject.string(key: String): String =
    (this[key] as? JsonPrimitive)?.content.orEmpty()

fun JsonObject.int(key: String): Int =
    (this[key] as? JsonPrimitive)?.content?.toIntOrNull() ?: 0

fun JsonObject.long(key: String): Long? =
    (this[key] as? JsonPrimitive)?.content?.toLongOrNull()

fun JsonObject.jsonArray(key: String): List<JsonElement> =
    (this[key] as? JsonArray)?.toList().orEmpty()

fun JsonObject.nestedObject(key: String): JsonObject? =
    this[key]?.jsonObject

fun urlEncode(value: String): String =
    URLEncoder.encode(value, Charsets.UTF_8).replace("+", "%20")

