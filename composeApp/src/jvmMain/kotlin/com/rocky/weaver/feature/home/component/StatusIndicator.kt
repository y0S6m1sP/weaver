package com.rocky.weaver.feature.home.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.model.ProjectStatus
import com.rocky.weaver.core.designsystem.components.LinearSurface
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.status_indicator_error_char
import com.rocky.weaver.resources.status_indicator_ready_char
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.jewel.ui.component.CircularProgressIndicator

@Composable
fun StatusIndicator(status: ProjectStatus) {
    LinearSurface(
        modifier = Modifier.size(40.dp),
        color = LinearTheme.colors.SurfaceSecondary,
        shape = CircleShape,
        border = LinearTheme.colors.BorderStandard
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            when (status) {
                ProjectStatus.READY -> LinearText(stringResource(Res.string.status_indicator_ready_char), color = LinearTheme.colors.SuccessEmerald, style = LinearTheme.typography.bodyEmphasis)
                ProjectStatus.ERROR -> LinearText(stringResource(Res.string.status_indicator_error_char), color = LinearTheme.colors.ErrorRed, style = LinearTheme.typography.bodyEmphasis)
                else -> CircularProgressIndicator(modifier = Modifier.size(20.dp))
            }
        }
    }
}
