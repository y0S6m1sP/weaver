package com.rocky.weaver.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

object LinearTheme {
    val colors = LinearColors
    val typography: LinearTypography
        @Composable
        get() = LocalLinearTypography.current
}

@Composable
fun LinearTheme(
    content: @Composable () -> Unit
) {
    val typography = getLinearTypography()

    CompositionLocalProvider(
        LocalLinearTypography provides typography
    ) {
        content()
    }
}
