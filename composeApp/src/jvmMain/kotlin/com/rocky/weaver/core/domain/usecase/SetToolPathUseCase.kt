package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.repository.ToolConfigRepository
import com.rocky.weaver.core.model.ToolType

class SetToolPathUseCase(private val repository: ToolConfigRepository) {
    operator fun invoke(tool: ToolType, path: String): Unit = when (tool) {
        ToolType.CODEQL -> repository.setCodeQLPath(path)
        ToolType.GRADLE -> repository.setGradlePath(path)
        ToolType.MAVEN -> repository.setMavenPath(path)
        ToolType.GRYPE -> repository.setGrypePath(path)
    }
}
