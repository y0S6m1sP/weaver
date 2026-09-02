package com.rocky.weaver.feature.openprojectwizard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rocky.weaver.core.domain.usecase.PickDirectoryUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class OpenProjectWizardViewModel(
    private val pickDirectoryUseCase: PickDirectoryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OpenProjectWizardState())
    val state: StateFlow<OpenProjectWizardState> = _state.asStateFlow()

    private val _effect = Channel<OpenProjectWizardEffect>()
    val effect = _effect.receiveAsFlow()

    fun processIntent(intent: OpenProjectWizardIntent) {
        when (intent) {
            OpenProjectWizardIntent.PickProjectDirectory -> {
                viewModelScope.launch {
                    val path = pickDirectoryUseCase("Select Project Directory")
                    if (path != null) {
                        _state.update { it.copy(projectPath = path) }
                    }
                }
            }

            OpenProjectWizardIntent.PickJavaVersionDirectory -> {
                viewModelScope.launch {
                    val path = pickDirectoryUseCase("Select Java Version Directory")
                    if (path != null) {
                        _state.update { it.copy(javaVersionPath = path) }
                    }
                }
            }

            OpenProjectWizardIntent.Confirm -> {
                val currentPath = _state.value.projectPath
                if (currentPath != null) {
                    sendEffect(OpenProjectWizardEffect.Confirm(currentPath, _state.value.javaVersionPath))
                }
            }

            OpenProjectWizardIntent.Reset -> {
                _state.value = OpenProjectWizardState()
            }
        }
    }

    private fun sendEffect(effect: OpenProjectWizardEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
