package com.rocky.weaver.core.data.repository
import com.rocky.weaver.core.domain.repository.HomeRepository

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.shell.ShellExecutor
import com.rocky.weaver.core.domain.error.ProjectError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.data.util.command.CodeQlCommandBuilder
import com.rocky.weaver.core.data.util.command.PlatformExecutable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class DefaultHomeRepository(
    private val shellExecutor: ShellExecutor,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : HomeRepository {

    override suspend fun checkDatabaseExists(projectPath: String): Boolean = withContext(ioDispatcher) {
        val dbDir = File(projectPath, AppConstants.Database.CODEQL_DB_DIR)
        dbDir.exists() && dbDir.list()?.isNotEmpty() == true
    }

    override suspend fun createCodeQLDatabase(
        cliPath: String,
        projectPath: String,
        sourcePath: String,
        javaHome: String?
    ): Result<String, ProjectError> {
         val projectDir = File(sourcePath)
        val outputDb = File(projectPath, AppConstants.Database.CODEQL_DB_DIR)
        
        withContext(ioDispatcher) {
            outputDb.parentFile?.mkdirs()
        }

        val isGradle = withContext(ioDispatcher) {
            File(projectDir, "build.gradle").exists() || File(projectDir, "build.gradle.kts").exists()
        }
        val command = if (isGradle) {
            "${PlatformExecutable.gradle} clean assemble --no-build-cache --no-daemon"
        } else {
            "${PlatformExecutable.maven} clean install -DskipTests"
        }

        val args = CodeQlCommandBuilder.buildCreateCodeQLDatabaseCommand(
            cliPath = cliPath,
            projectDir = projectDir,
            language = "java",
            outputDb = outputDb,
            command = command
        )
        val env = if (!javaHome.isNullOrBlank()) mapOf("JAVA_HOME" to javaHome) else null
        val result = shellExecutor.execute(args, projectDir, env)
        
        return if (result.exitCode == 0) {
            Result.Success("Database created successfully")
        } else {
            Result.Failure(ProjectError.DatabaseCreationFailed)
        }
    }
}
