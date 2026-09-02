package com.rocky.weaver.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rocky.weaver.core.designsystem.theme.LinearTheme

@Composable
fun AppShell(
    toolbarState: ToolbarState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LinearTheme.colors.MarketingBlack)
    ) {
        AppToolbar(state = toolbarState)
        content()
    }
}
