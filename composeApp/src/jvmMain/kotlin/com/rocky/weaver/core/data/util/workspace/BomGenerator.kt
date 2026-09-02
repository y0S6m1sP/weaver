package com.rocky.weaver.core.data.util.workspace

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.data.util.command.DependencyCommandBuilder
import com.rocky.weaver.core.data.util.command.toAnalysisResult
import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.shell.ShellExecutor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File

class BomGenerator(
    private val shellExecutor: ShellExecutor,
    private val scriptsDir: File,
    private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun generateGradle(
        gradlePath: String,
        projectDir: File,
        storagePath: String
    ): Result<String, AnalysisError> {
        val initScriptFile = File(scriptsDir, AppConstants.Files.INIT_SCRIPT)

        withContext(ioDispatcher) {
            if (!scriptsDir.exists()) scriptsDir.mkdirs()
            if (!initScriptFile.exists()) {
                initScriptFile.writeText(WorkspaceScriptTemplates.gradleInitScript)
            }
        }

        val commandArgs =
            DependencyCommandBuilder.buildGradleCycloneDxCommand(gradlePath, initScriptFile.absolutePath, storagePath)
        val result = shellExecutor.execute(commandArgs, projectDir)
        return result.toAnalysisResult("Gradle CycloneDX", "CycloneDX BOM generated successfully at $storagePath")
    }

    suspend fun generateMaven(
        mavenPath: String,
        projectDir: File,
        storagePath: String
    ): Result<String, AnalysisError> {
        val commandArgs = DependencyCommandBuilder.buildMavenCycloneDxCommand(mavenPath, storagePath)
        val result = shellExecutor.execute(commandArgs, projectDir)
        return result.toAnalysisResult("Maven CycloneDX", "CycloneDX BOM generated successfully at $storagePath")
    }
}
