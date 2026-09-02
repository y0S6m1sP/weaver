package com.rocky.weaver.app

import com.rocky.weaver.feature.home.HomeKey

data class MainState(
    val backStack: List<Any> = listOf(HomeKey)
)

sealed interface MainIntent {
    data class ReferenceNavigate(val screen: Any) : MainIntent
    data object PopBackStack : MainIntent
    data object NavigateToSettings : MainIntent
}
