package com.rocky.weaver.core.model

data class Project(
    val id: Long = 0,
    val name: String,
    val sourcePath: String,
    val projectPath: String,
    val javaVersionPath: String? = null,
    val status: ProjectStatus
)
