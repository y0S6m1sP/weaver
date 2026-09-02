package com.rocky.weaver.core.data.util.workspace

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.data.util.command.GrypeCommandBuilder
import com.rocky.weaver.core.data.util.command.toAnalysisResult
import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.shell.ShellExecutor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File

class GrypeScanRunner(
    private val shellExecutor: ShellExecutor,
    private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun run(grypePath: String, projectPath: String): Result<String, AnalysisError> {
        val bomFile = File(projectPath, AppConstants.Files.BOM_JSON)
        val exists = withContext(ioDispatcher) { bomFile.exists() }

        if (!exists) {
            return Result.Failure(AnalysisError.ReportFileNotFound(AppConstants.Files.BOM_JSON))
        }
        val outputFile = File(projectPath, AppConstants.Files.VULNERABILITY)

        val command = GrypeCommandBuilder.buildGrypeScanCommand(grypePath, bomFile, outputFile)
        val result = shellExecutor.execute(command)
        return result.toAnalysisResult("Grype", "Vulnerability scan complete. Output: ${outputFile.name}")
    }
}
