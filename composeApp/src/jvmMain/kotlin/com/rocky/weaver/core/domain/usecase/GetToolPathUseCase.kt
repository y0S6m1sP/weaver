package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.repository.ToolConfigRepository
import com.rocky.weaver.core.model.ToolType

class GetToolPathUseCase(private val repository: ToolConfigRepository) {
    operator fun invoke(tool: ToolType): String = when (tool) {
        ToolType.CODEQL -> repository.getCodeQLPath()
        ToolType.GRADLE -> repository.getGradlePath()
        ToolType.MAVEN -> repository.getMavenPath()
        ToolType.GRYPE -> repository.getGrypePath()
    }
}
