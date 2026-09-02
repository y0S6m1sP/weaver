package com.rocky.weaver.feature.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.components.*
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.core.model.Project
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.project_card_action_delete
import com.rocky.weaver.resources.project_card_action_recreate_db
import com.rocky.weaver.resources.project_card_menu_desc
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProjectCard(
    project: Project,
    onClick: () -> Unit,
    onDelete: (Project) -> Unit,
    onRecreateDb: (Project) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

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
            StatusIndicator(project.status)

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                LinearText(
                    text = project.name,
                    style = LinearTheme.typography.heading3,
                    color = LinearTheme.colors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearText(
                    text = project.sourcePath,
                    style = LinearTheme.typography.monoCaption,
                    color = LinearTheme.colors.TextQuaternary,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            StatusLabel(project.status)

            Spacer(modifier = Modifier.width(12.dp))

            Box {
                LinearButton(
                    onClick = { expanded = true },
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(4.dp),
                    backgroundColor = Color.Transparent,
                    borderColor = Color.Transparent
                ) {
                    Image(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(Res.string.project_card_menu_desc),
                        colorFilter = ColorFilter.tint(LinearTheme.colors.TextTertiary)
                    )
                }

                if (expanded) {
                    LinearPopupMenu(
                        onDismiss = { expanded = false },
                        offset = DpOffset(x = (-36).dp, y = 0.dp)
                    ) {
                        LinearPopupMenuItem(
                            text = stringResource(Res.string.project_card_action_recreate_db),
                            onClick = {
                                expanded = false
                                onRecreateDb(project)
                            }
                        )
                        LinearPopupMenuSeparator()
                        LinearPopupMenuItem(
                            text = stringResource(Res.string.project_card_action_delete),
                            onClick = {
                                expanded = false
                                onDelete(project)
                            },
                            danger = true
                        )
                    }
                }
            }
        }
    }
}
