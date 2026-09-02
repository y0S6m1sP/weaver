package com.rocky.weaver.core.model

enum class ProjectStatus {
    INITIALIZING,
    CREATING_DB,
    READY,
    ERROR;

    companion object {
        fun fromString(value: String): ProjectStatus = entries.find { it.name == value } ?: ERROR
    }
}
