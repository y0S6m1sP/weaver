package com.rocky.weaver.feature.settings

import com.rocky.weaver.core.model.ToolType
import com.rocky.weaver.core.model.ToolValidationResult

data class SettingsState(
    val codeqlPath: String = "",
    val gradlePath: String = "",
    val mavenPath: String = "",
    val grypePath: String = "",
    val codeqlValidation: ToolValidationResult = ToolValidationResult(false, "Initializing..."),
    val gradleValidation: ToolValidationResult = ToolValidationResult(false, "Initializing..."),
    val mavenValidation: ToolValidationResult = ToolValidationResult(false, "Initializing..."),
    val grypeValidation: ToolValidationResult = ToolValidationResult(false, "Initializing...")
)

sealed interface SettingsIntent {
    data class UpdateToolPath(val tool: ToolType, val path: String) : SettingsIntent
    data class PickToolPath(val tool: ToolType) : SettingsIntent
    data object ValidateTools : SettingsIntent
}
