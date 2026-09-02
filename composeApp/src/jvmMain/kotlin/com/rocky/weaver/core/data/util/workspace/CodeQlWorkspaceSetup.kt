package com.rocky.weaver.core.data.util.workspace

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.shell.ShellExecutor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File

data class CodeQlWorkspaceContext(
    val projectDbDir: File,
    val dbDir: File
)

class CodeQlWorkspaceSetup(
    private val shellExecutor: ShellExecutor,
    private val scriptsDir: File,
    private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun prepare(cliPath: String, projectPath: String): Result<CodeQlWorkspaceContext, AnalysisError> {
        val initResult = ensureInitialized(cliPath)
        if (initResult is Result.Failure) return initResult
        return getValidatedDbDir(projectPath)
    }

    suspend fun ensureInitialized(cliPath: String): Result<Unit, AnalysisError> {
        val qlPackFile = File(scriptsDir, AppConstants.Scripts.QL_PACK_FILE)

        return withContext(ioDispatcher) {
            try {
                if (!scriptsDir.exists()) {
                    scriptsDir.mkdirs()
                }

                AppConstants.Scripts.RESOURCE_FILES.forEach { fileName ->
                    val scriptResource = javaClass.classLoader.getResourceAsStream("scripts/$fileName")
                        ?: return@withContext Result.Failure(
                            AnalysisError.ExecutionFailed(
                                "CodeQL Pack Setup",
                                "Bundled script file not found in resources: $fileName"
                            )
                        )

                    val targetScriptFile = File(scriptsDir, fileName)
                    val resourceContent = scriptResource.bufferedReader().use { it.readText() }
                    if (!targetScriptFile.exists() || targetScriptFile.readText() != resourceContent) {
                        targetScriptFile.writeText(resourceContent)
                    }
                }

                syncReachabilityScripts()

                val qlPackContent = WorkspaceScriptTemplates.qlPackYaml
                val shouldInstall = !qlPackFile.exists() || qlPackFile.readText() != qlPackContent
                if (shouldInstall) {
                    qlPackFile.writeText(qlPackContent)

                    val installArgs = listOf(cliPath, "pack", "install")
                    val result = shellExecutor.execute(installArgs, scriptsDir)

                    if (result.exitCode != 0) {
                        return@withContext Result.Failure(
                            AnalysisError.ExecutionFailed(
                                "CodeQL pack install",
                                "Exit code: ${result.exitCode}. Error: ${result.stdErr}"
                            )
                        )
                    }
                }

                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Failure(AnalysisError.ExecutionFailed("CodeQL Pack Setup", e.message ?: "Unknown error"))
            }
        }
    }

    private fun syncReachabilityScripts() {
        try {
            val manifestPath = "${AppConstants.Scripts.REACHABILITY_SCRIPTS_RESOURCE_DIR}/${AppConstants.Scripts.REACHABILITY_MANIFEST_FILE}"
            val manifestStream = javaClass.classLoader.getResourceAsStream(manifestPath) ?: return
            val fileNames = manifestStream.bufferedReader().use { it.readText() }
                .lines().map { it.trim() }.filter { it.isNotBlank() }

            fileNames.forEach { fileName ->
                val resourcePath = "${AppConstants.Scripts.REACHABILITY_SCRIPTS_RESOURCE_DIR}/$fileName"
                val stream = javaClass.classLoader.getResourceAsStream(resourcePath) ?: return@forEach
                val content = stream.bufferedReader().use { it.readText() }
                val target = File(scriptsDir, fileName)
                if (!target.exists() || target.readText() != content) {
                    target.writeText(content)
                }
            }
        } catch (_: Exception) {

        }
    }

    fun getValidatedDbDir(projectPath: String): Result<CodeQlWorkspaceContext, AnalysisError> {
        val projectDbDir = File(projectPath)
        if (!projectDbDir.exists()) {
            return Result.Failure(
                AnalysisError.ExecutionFailed(
                    "CodeQL",
                    "Project storage directory does not exist: $projectPath"
                )
            )
        }

        val dbDir = File(projectDbDir, AppConstants.Database.CODEQL_DB_DIR)
        if (!dbDir.exists()) {
            return Result.Failure(AnalysisError.DatabaseNotFound)
        }
        return Result.Success(CodeQlWorkspaceContext(projectDbDir, dbDir))
    }
}
