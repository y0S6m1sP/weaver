package com.rocky.weaver.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rocky.weaver.core.domain.usecase.GetToolPathUseCase
import com.rocky.weaver.core.domain.usecase.PickFileUseCase
import com.rocky.weaver.core.domain.usecase.SetToolPathUseCase
import com.rocky.weaver.core.domain.usecase.ValidateToolUseCase
import com.rocky.weaver.core.model.ToolType
import com.rocky.weaver.core.model.ToolValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val getToolPathUseCase: GetToolPathUseCase,
    private val setToolPathUseCase: SetToolPathUseCase,
    private val validateToolUseCase: ValidateToolUseCase,
    private val pickFileUseCase: PickFileUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        _state.update {
            it.copy(
                codeqlPath = getToolPathUseCase(ToolType.CODEQL),
                gradlePath = getToolPathUseCase(ToolType.GRADLE),
                mavenPath = getToolPathUseCase(ToolType.MAVEN),
                grypePath = getToolPathUseCase(ToolType.GRYPE)
            )
        }
        processIntent(SettingsIntent.ValidateTools)
    }

    fun processIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.UpdateToolPath -> updateToolPath(intent.tool, intent.path)
            is SettingsIntent.PickToolPath -> pickToolPath(intent.tool)
            SettingsIntent.ValidateTools -> ToolType.entries.forEach { validateTool(it, getPath(it)) }
        }
    }

    private fun updateToolPath(tool: ToolType, path: String) {
        setToolPathUseCase(tool, path)
        updatePath(tool, path)
        validateTool(tool, path)
    }

    private fun validateTool(tool: ToolType, path: String) {
        updateValidation(tool, ToolValidationResult(false, "Checking..."))
        viewModelScope.launch {
            updateValidation(tool, validateToolUseCase(tool, path))
        }
    }

    private fun pickToolPath(tool: ToolType) {
        viewModelScope.launch {
            val path = pickFileUseCase(tool.pickTitle, null, tool.pickExtensions)
            if (path != null) updateToolPath(tool, path)
        }
    }

    private fun getPath(tool: ToolType): String = when (tool) {
        ToolType.CODEQL -> _state.value.codeqlPath
        ToolType.GRADLE -> _state.value.gradlePath
        ToolType.MAVEN -> _state.value.mavenPath
        ToolType.GRYPE -> _state.value.grypePath
    }

    private fun updatePath(tool: ToolType, path: String) {
        _state.update {
            when (tool) {
                ToolType.CODEQL -> it.copy(codeqlPath = path)
                ToolType.GRADLE -> it.copy(gradlePath = path)
                ToolType.MAVEN -> it.copy(mavenPath = path)
                ToolType.GRYPE -> it.copy(grypePath = path)
            }
        }
    }

    private fun updateValidation(tool: ToolType, result: ToolValidationResult) {
        _state.update {
            when (tool) {
                ToolType.CODEQL -> it.copy(codeqlValidation = result)
                ToolType.GRADLE -> it.copy(gradleValidation = result)
                ToolType.MAVEN -> it.copy(mavenValidation = result)
                ToolType.GRYPE -> it.copy(grypeValidation = result)
            }
        }
    }
}
