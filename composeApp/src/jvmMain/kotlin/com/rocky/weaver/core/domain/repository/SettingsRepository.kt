package com.rocky.weaver.core.domain.repository

import com.rocky.weaver.core.model.ToolValidationResult

interface SettingsRepository {
    suspend fun validateCodeQL(path: String): ToolValidationResult
    suspend fun validateGradle(path: String): ToolValidationResult
    suspend fun validateMaven(path: String): ToolValidationResult
    suspend fun validateGrype(path: String): ToolValidationResult
}
