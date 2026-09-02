package com.rocky.weaver.core.data.util.command

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.shell.CommandResult
import com.rocky.weaver.core.domain.result.Result

fun CommandResult.toAnalysisResult(
    toolName: String,
    successMessage: String
): Result<String, AnalysisError> {
    return if (this.exitCode == 0) {
        Result.Success(successMessage)
    } else {
        Result.Failure(
            AnalysisError.ExecutionFailed(
                toolName,
                "Exit code: ${this.exitCode}. Error: ${this.stdErr}"
            )
        )
    }
}
