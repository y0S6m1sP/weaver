package com.rocky.weaver.core.model

data class CallGraphReport(
    val relationships: List<CallGraphRelationship>
)

data class CallGraphRelationship(
    val caller: String,
    val relation: CallGraphRelation,
    val callee: String
)

enum class CallGraphRelation(val rawValue: String, val displayName: String) {
    Direct("direct", "Direct"),
    Poly("poly", "Polymorphic"),
    Unknown("unknown", "Unknown");

    companion object {
        fun fromRaw(value: String?): CallGraphRelation = when (value?.trim()?.lowercase()) {
            "calls", "direct" -> Direct
            "poly", "polymorphic" -> Poly
            else -> Unknown
        }
    }
}
