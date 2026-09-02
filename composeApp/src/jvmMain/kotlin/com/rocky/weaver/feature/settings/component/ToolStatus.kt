package com.rocky.weaver.feature.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.components.LinearSurface
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.core.model.ToolValidationResult
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.tool_status_click_to_set_path
import org.jetbrains.compose.resources.stringResource

@Composable
fun ToolStatus(
    toolName: String,
    currentPath: String,
    validationResult: ToolValidationResult,
    onClick: () -> Unit
) {
    val isConnected = validationResult.isValid
    val statusMessage = validationResult.message

    LinearSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = LinearTheme.colors.Surface,
        border = LinearTheme.colors.BorderStandard,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        color = if (isConnected) LinearTheme.colors.SuccessEmerald else LinearTheme.colors.ErrorRed,
                        shape = CircleShape
                    )
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                LinearText(
                    text = toolName,
                    style = LinearTheme.typography.heading3,
                    color = LinearTheme.colors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearText(
                    text = currentPath.ifBlank { stringResource(Res.string.tool_status_click_to_set_path) },
                    style = LinearTheme.typography.monoCaption,
                    color = if (isConnected) LinearTheme.colors.TextTertiary else LinearTheme.colors.ErrorRed,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            LinearText(
                text = statusMessage,
                style = LinearTheme.typography.label,
                color = if (isConnected) LinearTheme.colors.SuccessGreen else LinearTheme.colors.ErrorRed,
                maxLines = 1
            )
        }
    }
}
