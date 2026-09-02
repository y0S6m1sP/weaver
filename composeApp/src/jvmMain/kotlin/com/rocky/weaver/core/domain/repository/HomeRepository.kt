package com.rocky.weaver.core.domain.repository

import com.rocky.weaver.core.domain.error.ProjectError
import com.rocky.weaver.core.domain.result.Result

interface HomeRepository {
    suspend fun checkDatabaseExists(projectPath: String): Boolean
    suspend fun createCodeQLDatabase(cliPath: String, projectPath: String, sourcePath: String, javaHome: String? = null): Result<String, ProjectError>
}
