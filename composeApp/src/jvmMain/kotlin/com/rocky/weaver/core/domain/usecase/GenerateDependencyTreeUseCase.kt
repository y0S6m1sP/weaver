package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.repository.WorkspaceRepository
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.ToolType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

open class GenerateDependencyTreeUseCase(
    private val workspaceRepository: WorkspaceRepository,
    private val getToolPathUseCase: GetToolPathUseCase
) {
    open suspend operator fun invoke(sourcePath: String, storagePath: String): Result<String, AnalysisError> =
        withContext(Dispatchers.IO) {
            val projectDir = File(sourcePath)
            if (!projectDir.exists()) {
                return@withContext Result.Failure(
                    AnalysisError.ExecutionFailed(
                        "Project",
                        "Project directory not found"
                    )
                )
            }

            val isGradle = File(projectDir, "build.gradle").exists() || File(projectDir, "build.gradle.kts").exists()
            val isMaven = File(projectDir, "pom.xml").exists()

            if (!isGradle && !isMaven) {
                return@withContext Result.Failure(
                    AnalysisError.ExecutionFailed(
                        "Project",
                        "Unsupported project type. Only Gradle and Maven are supported."
                    )
                )
            }

            val bomResult = if (isGradle) {
                workspaceRepository.generateGradleDependencyTree(
                    gradlePath = getToolPathUseCase(ToolType.GRADLE),
                    projectDir = projectDir,
                    storagePath = storagePath
                )
            } else {
                workspaceRepository.generateMavenDependencyTree(
                    mavenPath = getToolPathUseCase(ToolType.MAVEN),
                    projectDir = projectDir,
                    storagePath = storagePath
                )
            }

            when (bomResult) {
                is Result.Failure -> bomResult
                is Result.Success -> Result.Success(
                    "${bomResult.data} Dependency details will be analyzed on demand."
                )
            }
        }
}
