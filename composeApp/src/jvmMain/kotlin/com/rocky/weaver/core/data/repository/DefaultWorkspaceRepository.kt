package com.rocky.weaver.core.data.repository
import com.rocky.weaver.core.domain.repository.WorkspaceRepository

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.data.util.command.CodeQlCommandBuilder
import com.rocky.weaver.core.data.util.command.toAnalysisResult
import com.rocky.weaver.core.data.util.workspace.BomGenerator
import com.rocky.weaver.core.data.util.workspace.CodeQlWorkspaceSetup
import com.rocky.weaver.core.data.util.workspace.GrypeScanRunner
import com.rocky.weaver.core.data.util.workspace.SarifReachabilityParser
import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.shell.ShellExecutor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

class DefaultWorkspaceRepository(
    private val shellExecutor: ShellExecutor,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : WorkspaceRepository {

    private val userHome = System.getProperty("user.home")
    private val weaverGlobalDir = File(userHome, AppConstants.APP_DIR_NAME)
    private val scriptsDir = File(weaverGlobalDir, AppConstants.Scripts.CODEQL_SCRIPTS_DIR)

    private val bomGenerator = BomGenerator(shellExecutor, scriptsDir, ioDispatcher)
    private val grypeScanRunner = GrypeScanRunner(shellExecutor, ioDispatcher)
    private val codeQlWorkspaceSetup = CodeQlWorkspaceSetup(shellExecutor, scriptsDir, ioDispatcher)

    override suspend fun generateGradleDependencyTree(
        gradlePath: String,
        projectDir: File,
        storagePath: String
    ): Result<String, AnalysisError> = bomGenerator.generateGradle(gradlePath, projectDir, storagePath)

    override suspend fun generateMavenDependencyTree(
        mavenPath: String,
        projectDir: File,
        storagePath: String
    ): Result<String, AnalysisError> = bomGenerator.generateMaven(mavenPath, projectDir, storagePath)

    override suspend fun runGrypeScan(
        grypePath: String,
        projectPath: String
    ): Result<String, AnalysisError> = grypeScanRunner.run(grypePath, projectPath)

    override suspend fun analyzeProject(cliPath: String, projectPath: String): Result<String, AnalysisError> {
        try {
            val dirsResult = codeQlWorkspaceSetup.getValidatedDbDir(projectPath)
            if (dirsResult is Result.Failure) return dirsResult
            val (projectDbDir, dbDir) = (dirsResult as Result.Success).data

            val outputFile = File(projectDbDir, AppConstants.Files.SARIF)
            val querySuite = "codeql/java-queries:codeql-suites/java-code-scanning.qls"

            val args = CodeQlCommandBuilder.buildAnalyzeCodeQLCommand(
                cliPath = cliPath,
                database = dbDir,
                queries = listOf(querySuite),
                format = "sarif-latest",
                output = outputFile,
                download = true
            )
            val result = shellExecutor.execute(args)

            return result.toAnalysisResult("CodeQL Analysis", "Analysis complete. Report saved to ${outputFile.name}")
        } catch (e: Exception) {
            return Result.Failure(AnalysisError.ExecutionFailed("CodeQL Analysis", e.message))
        }
    }

    override suspend fun generateCallGraph(cliPath: String, projectPath: String): Result<String, AnalysisError> {
        try {
            val workspaceResult = codeQlWorkspaceSetup.prepare(cliPath, projectPath)
            if (workspaceResult is Result.Failure) return workspaceResult
            val (projectDbDir, dbDir) = (workspaceResult as Result.Success).data

            val outputFile = File(projectDbDir, AppConstants.Files.BQRS_OUTPUT)
            val queryFile = File(scriptsDir, AppConstants.Scripts.QUERY_FILE)

            val queryFileExists = withContext(ioDispatcher) { queryFile.exists() }
            if (!queryFileExists) {
                return Result.Failure(AnalysisError.QueryFileNotFound)
            }

            val queryArgs = CodeQlCommandBuilder.buildRunCodeQLQueryCommand(cliPath, dbDir, queryFile, outputFile)
            val queryResult = shellExecutor.execute(queryArgs)

            if (queryResult.exitCode == 0) {
                val jsonOutputFile = File(projectDbDir, AppConstants.Files.JSON_OUTPUT)
                val decodeArgs = CodeQlCommandBuilder.buildDecodeBqrsCommand(cliPath, outputFile, jsonOutputFile, "json")
                val decodeResult = shellExecutor.execute(decodeArgs)

                return if (decodeResult.exitCode == 0) {
                    Result.Success("Call Graph analysis complete. Output: ${jsonOutputFile.name}")
                } else {
                    Result.Failure(AnalysisError.BqrsDecodeFailed)
                }
            } else {
                return Result.Failure(
                    AnalysisError.ExecutionFailed(
                        "CodeQL Query",
                        "Exit code: ${queryResult.exitCode}. Stderr: ${queryResult.stdErr}"
                    )
                )
            }
        } catch (e: Exception) {
            return Result.Failure(AnalysisError.ExecutionFailed("CodeQL Query", e.message))
        }
    }

    override suspend fun checkCodeQlReachabilityBatch(
        cliPath: String,
        projectPath: String,
        vulnToGhsa: Map<String, String>
    ): Result<List<String>, AnalysisError> {
        try {
            if (vulnToGhsa.isEmpty()) return Result.Success(emptyList())

            val workspaceResult = codeQlWorkspaceSetup.prepare(cliPath, projectPath)
            if (workspaceResult is Result.Failure) return workspaceResult
            val (projectDbDir, dbDir) = (workspaceResult as Result.Success).data

            val qlFiles = withContext(ioDispatcher) {
                vulnToGhsa.values.distinct().mapNotNull { ghsaId ->
                    val f = File(scriptsDir, "$ghsaId.ql")
                    if (f.exists()) f.absolutePath else null
                }
            }

            if (qlFiles.isEmpty()) return Result.Success(emptyList())

            val outputFile = File(projectDbDir, "reachability_batch.sarif")

            val args = CodeQlCommandBuilder.buildAnalyzeCodeQLCommand(
                cliPath = cliPath,
                database = dbDir,
                queries = qlFiles,
                format = "sarif-latest",
                output = outputFile,
                download = false
            )
            val result = shellExecutor.execute(args)

            if (result.exitCode == 0) {
                val reachedVulnIds = withContext(ioDispatcher) {
                    try {
                        if (outputFile.exists()) {
                            SarifReachabilityParser.parse(outputFile.readText(), vulnToGhsa, json)
                        } else {
                            emptyList()
                        }
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
                return Result.Success(reachedVulnIds)
            } else {
                return Result.Failure(
                    AnalysisError.ExecutionFailed(
                        "CodeQL Batch Reachability Analysis",
                        "Exit code: ${result.exitCode}. Error: ${result.stdErr}"
                    )
                )
            }
        } catch (e: Exception) {
            return Result.Failure(AnalysisError.ExecutionFailed("CodeQL Batch Reachability Analysis", e.message))
        }
    }
}
