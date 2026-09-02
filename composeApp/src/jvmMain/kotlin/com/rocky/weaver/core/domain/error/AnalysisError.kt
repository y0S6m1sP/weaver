package com.rocky.weaver.core.domain.error

sealed class AnalysisError : DomainError {
    abstract override val message: String
    
    data class ReportFileNotFound(
        val fileName: String
    ) : AnalysisError() {
        override val message = "Report file not found: $fileName"
        override val technicalDetails: String = fileName
    }
    
    data class ExecutionFailed(
        val tool: String,
        override val technicalDetails: String?
    ) : AnalysisError() {
        override val message = "$tool execution failed"
    }
    
    data object DatabaseNotFound : AnalysisError() {
        override val message = "CodeQL database not found. Please run analysis first."
    }
    
    data object QueryFileNotFound : AnalysisError() {
        override val message = "CodeQL query file not found"
    }
    
    data object BqrsDecodeFailed : AnalysisError() {
        override val message = "Failed to decode BQRS results"
    }
}
