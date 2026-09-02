package com.rocky.weaver.feature.openprojectwizard

data class OpenProjectWizardState(
    val projectPath: String? = null,
    val javaVersionPath: String? = null
)

sealed interface OpenProjectWizardIntent {
    data object PickProjectDirectory : OpenProjectWizardIntent
    data object PickJavaVersionDirectory : OpenProjectWizardIntent
    data object Confirm : OpenProjectWizardIntent
    data object Reset : OpenProjectWizardIntent
}

sealed interface OpenProjectWizardEffect {
    data class Confirm(val projectPath: String, val javaVersionPath: String?) : OpenProjectWizardEffect
}
