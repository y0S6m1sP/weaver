package com.rocky.weaver.app

import androidx.lifecycle.ViewModel
import com.rocky.weaver.feature.settings.SettingsKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel : ViewModel() {
    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    fun processIntent(intent: MainIntent) {
        when (intent) {
            is MainIntent.ReferenceNavigate -> {
                _state.update { it.copy(backStack = it.backStack + intent.screen) }
            }
            MainIntent.PopBackStack -> {
                _state.update { state ->
                    val newStack = if (state.backStack.size > 1) {
                        state.backStack.dropLast(1)
                    } else {
                        state.backStack
                    }
                    state.copy(backStack = newStack)
                }
            }
            MainIntent.NavigateToSettings -> {
                _state.update { it.copy(backStack = it.backStack + SettingsKey) }
            }
        }
    }
}
