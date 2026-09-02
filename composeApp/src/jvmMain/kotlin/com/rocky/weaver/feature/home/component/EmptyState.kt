package com.rocky.weaver.feature.home.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import org.jetbrains.compose.resources.stringResource
import com.rocky.weaver.resources.*

@Composable
fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.offset(y = (-32).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearText(
                text = stringResource(Res.string.home_empty_title),
                style = LinearTheme.typography.heading2,
                color = LinearTheme.colors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearText(
                text = stringResource(Res.string.home_empty_subtitle),
                style = LinearTheme.typography.body,
                color = LinearTheme.colors.TextTertiary
            )
        }
    }
}
