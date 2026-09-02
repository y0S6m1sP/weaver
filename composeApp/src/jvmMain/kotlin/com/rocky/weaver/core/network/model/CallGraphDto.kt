package com.rocky.weaver.core.network.model

import com.rocky.weaver.core.model.CallGraphRelation
import com.rocky.weaver.core.model.CallGraphRelationship
import com.rocky.weaver.core.model.CallGraphReport
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class CallGraphDto(
    @SerialName("#select")
    val select: BqrsSelectDto? = null,

    // Fallback if 'tuples' is directly at the root
    val tuples: List<List<JsonElement>>? = null
) {
    fun toDomain(): CallGraphReport {
        val actualTuples = select?.tuples ?: tuples ?: emptyList()
        val relationships = actualTuples.mapNotNull { arr ->
            if (arr.size >= 3) {
                val caller = arr[0].jsonPrimitive.content
                val relation = CallGraphRelation.fromRaw(arr[1].jsonPrimitive.content)
                val callee = arr[2].jsonPrimitive.content
                CallGraphRelationship(caller, relation, callee)
            } else {
                null
            }
        }
        return CallGraphReport(relationships)
    }
}

@Serializable
data class BqrsSelectDto(
    val tuples: List<List<JsonElement>> = emptyList()
)
