package com.rocky.weaver.feature.workspace.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.core.designsystem.components.LinearText

@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        LinearText(
            text = message,
            style = LinearTheme.typography.body,
            color = LinearTheme.colors.TextTertiary
        )
    }
}
