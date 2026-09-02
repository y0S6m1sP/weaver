package com.rocky.weaver.feature.openprojectwizard.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.components.LinearSurface
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.core.util.CommonUtils

@Composable
fun PathPicker(
    title: String,
    path: String?,
    placeholder: String,
    onClick: () -> Unit,
    isDetail: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LinearText(
            text = title,
            style = LinearTheme.typography.heading3,
            color = LinearTheme.colors.TextPrimary
        )

        LinearSurface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            color = LinearTheme.colors.Surface,
            border = LinearTheme.colors.BorderStandard,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LinearText(
                    text = if (path.isNullOrBlank()) placeholder else path,
                    style = LinearTheme.typography.monoCaption,
                    color = if (path.isNullOrBlank()) LinearTheme.colors.TextTertiary else LinearTheme.colors.TextSecondary,
                    maxLines = 1
                )
            }
        }

        if (isDetail && !path.isNullOrBlank()) {
            LinearText(
                text = "Project will be create in: ~/Weaver/${CommonUtils.getProjectName(path)}",
                style = LinearTheme.typography.body,
                color = LinearTheme.colors.TextQuaternary,
            )
        }
    }
}