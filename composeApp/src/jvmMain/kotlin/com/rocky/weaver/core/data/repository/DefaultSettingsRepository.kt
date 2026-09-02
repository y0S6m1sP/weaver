package com.rocky.weaver.core.data.repository
import com.rocky.weaver.core.domain.repository.SettingsRepository

import com.rocky.weaver.core.shell.ShellExecutor
import com.rocky.weaver.core.model.ToolValidationResult
import com.rocky.weaver.core.data.util.command.GrypeCommandBuilder

class DefaultSettingsRepository(
    private val shellExecutor: ShellExecutor
) : SettingsRepository {

    private suspend fun validateTool(
        path: String,
        isGrype: Boolean = false,
        versionParser: (String) -> String
    ): ToolValidationResult {
        val result = shellExecutor.execute(GrypeCommandBuilder.buildToolVersionCommand(path, isGrype))
        return if (result.isSuccess()) {
            val ver = versionParser(result.stdOut)
            ToolValidationResult(true, "v$ver")
        } else {
            ToolValidationResult(false, "Not Found")
        }
    }

    override suspend fun validateCodeQL(path: String): ToolValidationResult =
        validateTool(path) { stdOut ->
            stdOut.lines().firstOrNull()?.substringAfter("version ") ?: "?"
        }

    override suspend fun validateGradle(path: String): ToolValidationResult =
        validateTool(path) { stdOut ->
            stdOut.lines().find { it.startsWith("Gradle ") }?.substringAfter("Gradle ")?.trim() ?: "Unknown"
        }

    override suspend fun validateMaven(path: String): ToolValidationResult =
        validateTool(path) { stdOut ->
            stdOut.lines().find { it.contains("Apache Maven") }?.substringAfter("Apache Maven ")?.substringBefore(" ") ?: "Unknown"
        }

    override suspend fun validateGrype(path: String): ToolValidationResult =
        validateTool(path, isGrype = true) { stdOut ->
            stdOut.lines().find { it.startsWith("Version:") }?.substringAfter("Version:")?.trim() ?: "Unknown"
        }
}
