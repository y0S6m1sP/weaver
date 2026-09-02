package com.rocky.weaver.core.data.util.report

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.CallGraphReport
import com.rocky.weaver.core.network.model.CallGraphDto
import com.rocky.weaver.core.network.model.GrypeDto
import kotlinx.serialization.json.Json
import java.io.File

class ReportFileLoader(private val json: Json) {

    fun loadCallGraph(projectPath: String): Result<CallGraphReport, AnalysisError> {
        val file = File(projectPath, AppConstants.Files.CALL_GRAPH)
        if (!file.exists()) return Result.Failure(AnalysisError.ReportFileNotFound(AppConstants.Files.CALL_GRAPH))
        val dto = json.decodeFromString<CallGraphDto>(file.readText())
        return Result.Success(dto.toDomain())
    }

    fun loadGrypeReport(projectPath: String): Result<GrypeDto, AnalysisError> {
        val file = File(projectPath, AppConstants.Files.VULNERABILITY)
        if (!file.exists()) return Result.Failure(AnalysisError.ReportFileNotFound(AppConstants.Files.VULNERABILITY))
        return Result.Success(json.decodeFromString(file.readText()))
    }


}
