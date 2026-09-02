package com.rocky.weaver.feature.workspace.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.console_ready
import org.jetbrains.compose.resources.stringResource

@Composable
fun LogConsole(
    logs: List<String>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(LinearTheme.colors.MarketingBlack)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        val lastLog = logs.lastOrNull() ?: stringResource(Res.string.console_ready)
        LinearText(
            text = lastLog,
            color = LinearTheme.colors.TextQuaternary,
            style = LinearTheme.typography.monoCaption,
            maxLines = 1
        )
    }
}
