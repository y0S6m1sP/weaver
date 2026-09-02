package com.rocky.weaver.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.model.ProjectStatus
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.status_label_building_db
import com.rocky.weaver.resources.status_label_error
import com.rocky.weaver.resources.status_label_initializing
import com.rocky.weaver.resources.status_label_ready
import org.jetbrains.compose.resources.stringResource

@Composable
fun StatusLabel(status: ProjectStatus) {
    val (text, color) = when (status) {
        ProjectStatus.READY -> stringResource(Res.string.status_label_ready) to LinearTheme.colors.SuccessEmerald
        ProjectStatus.ERROR -> stringResource(Res.string.status_label_error) to LinearTheme.colors.ErrorRed
        ProjectStatus.CREATING_DB -> stringResource(Res.string.status_label_building_db) to LinearTheme.colors.TextTertiary
        ProjectStatus.INITIALIZING -> stringResource(Res.string.status_label_initializing) to LinearTheme.colors.TextTertiary
    }

    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color, RoundedCornerShape(50))
            )
            Spacer(modifier = Modifier.width(6.dp))
            LinearText(
                text = text,
                style = LinearTheme.typography.caption,
                color = color
            )
        }
    }
}
