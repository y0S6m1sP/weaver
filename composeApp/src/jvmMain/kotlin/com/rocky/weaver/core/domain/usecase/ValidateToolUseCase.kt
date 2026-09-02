package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.repository.SettingsRepository
import com.rocky.weaver.core.model.ToolType
import com.rocky.weaver.core.model.ToolValidationResult

class ValidateToolUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(tool: ToolType, path: String): ToolValidationResult = when (tool) {
        ToolType.CODEQL -> repository.validateCodeQL(path)
        ToolType.GRADLE -> repository.validateGradle(path)
        ToolType.MAVEN -> repository.validateMaven(path)
        ToolType.GRYPE -> repository.validateGrype(path)
    }
}
