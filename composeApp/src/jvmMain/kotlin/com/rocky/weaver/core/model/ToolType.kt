package com.rocky.weaver.core.model

enum class ToolType(
    val pickTitle: String,
    val pickExtensions: List<String>
) {
    CODEQL("Select CodeQL Executable", listOf("exe", "cmd", "bat")),
    GRADLE("Select Gradle Executable", listOf("exe", "bat", "cmd")),
    MAVEN("Select Maven Executable", listOf("exe", "cmd", "bat")),
    GRYPE("Select Grype Executable", listOf("exe"))
}
