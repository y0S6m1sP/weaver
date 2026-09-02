package com.rocky.weaver.core.domain.repository

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import java.io.File

interface WorkspaceRepository {
    suspend fun generateGradleDependencyTree(
        gradlePath: String,
        projectDir: File,
        storagePath: String
    ): Result<String, AnalysisError>

    suspend fun generateMavenDependencyTree(
        mavenPath: String,
        projectDir: File,
        storagePath: String
    ): Result<String, AnalysisError>

    suspend fun runGrypeScan(grypePath: String, projectPath: String): Result<String, AnalysisError>
    suspend fun analyzeProject(cliPath: String, projectPath: String): Result<String, AnalysisError>
    suspend fun generateCallGraph(cliPath: String, projectPath: String): Result<String, AnalysisError>

    suspend fun checkCodeQlReachabilityBatch(
        cliPath: String,
        projectPath: String,
        vulnToGhsa: Map<String, String>
    ): Result<List<String>, AnalysisError>
}
