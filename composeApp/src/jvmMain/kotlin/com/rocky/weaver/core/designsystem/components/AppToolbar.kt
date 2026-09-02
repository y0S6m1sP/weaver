package com.rocky.weaver.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.home_action_open_project
import com.rocky.weaver.resources.home_search_placeholder
import com.rocky.weaver.resources.home_title_projects
import com.rocky.weaver.resources.settings_dark
import com.rocky.weaver.resources.settings_title
import com.rocky.weaver.resources.workspace_action_run_analysis
import com.rocky.weaver.resources.workspace_status_analyzing
import com.rocky.weaver.resources.workspace_status_completed
import com.rocky.weaver.resources.workspace_status_failed
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.jewel.ui.component.CircularProgressIndicator

private val TOOLBAR_HEIGHT = 68.dp

sealed interface ToolbarState {

    data class Home(
        val searchQuery: String,
        val onSearchChange: (String) -> Unit,
        val onOpenProject: () -> Unit,
        val onNavigateToSettings: () -> Unit
    ) : ToolbarState

    data class Workspace(
        val projectName: String,
        val status: WorkspaceToolbarStatus,
        val selectedTab: Int,
        val tabTitles: List<String>,
        val onBack: () -> Unit,
        val onRunAnalysis: () -> Unit,
        val onTabSelected: (Int) -> Unit
    ) : ToolbarState

    data class Settings(
        val onBack: () -> Unit
    ) : ToolbarState

    data class OpenProjectWizard(
        val onBack: () -> Unit,
        val onConfirm: () -> Unit
    ) : ToolbarState
}

sealed interface WorkspaceToolbarStatus {
    data object Idle : WorkspaceToolbarStatus
    data object Analyzing : WorkspaceToolbarStatus
    data object Completed : WorkspaceToolbarStatus
    data class Error(val message: String) : WorkspaceToolbarStatus
    data class AutoScoring(val completed: Int, val total: Int) : WorkspaceToolbarStatus
}

@Composable
fun AppToolbar(
    state: ToolbarState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(LinearTheme.colors.MarketingBlack)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(TOOLBAR_HEIGHT)
                .padding(horizontal = 48.dp)
        ) {
            val centerWidth = maxWidth / 3

            Box(
                Modifier.align(Alignment.CenterStart),
                contentAlignment = Alignment.CenterStart
            ) {
                ToolbarLeftZone(state)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(centerWidth)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                ToolbarCenterZone(state = state)
            }

            Box(
                Modifier.align(Alignment.CenterEnd),
                contentAlignment = Alignment.CenterEnd
            ) {
                ToolbarRightZone(state)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(LinearTheme.colors.BorderSubtle)
        )
    }
}

@Composable
private fun ToolbarLeftZone(state: ToolbarState) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when (state) {
            is ToolbarState.Home -> {
                LinearText(
                    text = stringResource(Res.string.home_title_projects),
                    style = LinearTheme.typography.bodyMedium,
                    color = LinearTheme.colors.TextPrimary
                )
            }

            is ToolbarState.Workspace -> BreadcrumbRow(
                leadLabel = stringResource(Res.string.home_title_projects),
                leadOnClick = state.onBack,
                currentLabel = state.projectName
            )

            is ToolbarState.Settings -> BreadcrumbRow(
                leadLabel = stringResource(Res.string.home_title_projects),
                leadOnClick = state.onBack,
                currentLabel = stringResource(Res.string.settings_title)
            )

            is ToolbarState.OpenProjectWizard -> BreadcrumbRow(
                leadLabel = stringResource(Res.string.home_title_projects),
                leadOnClick = state.onBack,
                currentLabel = "OpenProject"
            )
        }
    }
}

@Composable
private fun BreadcrumbRow(leadLabel: String, leadOnClick: () -> Unit, currentLabel: String) {
    BreadcrumbLink(label = leadLabel, onClick = leadOnClick)
    LinearText(
        text = "/",
        style = LinearTheme.typography.bodyMedium,
        color = LinearTheme.colors.TextQuaternary
    )
    LinearText(
        text = currentLabel,
        style = LinearTheme.typography.bodyMedium,
        color = LinearTheme.colors.TextPrimary
    )
}

@Composable
private fun BreadcrumbLink(label: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    LinearText(
        text = label,
        style = LinearTheme.typography.bodyMedium,
        color = if (isHovered) LinearTheme.colors.TextSecondary else LinearTheme.colors.TextTertiary,
        modifier = Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    )
}

@Composable
private fun ToolbarCenterZone(
    state: ToolbarState
) {
    when (state) {
        is ToolbarState.Home -> {
            LinearTextField(
                value = state.searchQuery,
                onValueChange = state.onSearchChange,
                placeholder = stringResource(Res.string.home_search_placeholder),
                modifier = Modifier.fillMaxWidth(),
                textStyle = LinearTheme.typography.label,
                contentPaddingHorizontal = 16.dp
            )
        }

        is ToolbarState.Workspace -> {
            Row(
                modifier = Modifier.fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.tabTitles.forEachIndexed { index, title ->
                    ToolbarTab(
                        title = title,
                        isSelected = index == state.selectedTab,
                        onClick = { state.onTabSelected(index) }
                    )
                }
            }
        }

        is ToolbarState.Settings, is ToolbarState.OpenProjectWizard -> {}
    }
}

@Composable
private fun ToolbarRightZone(state: ToolbarState) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (state) {
            is ToolbarState.Home -> {
                IconCircleButton(
                    onClick = state.onNavigateToSettings
                ) {
                    Image(
                        painter = painterResource(Res.drawable.settings_dark),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        colorFilter = ColorFilter.tint(LinearTheme.colors.TextSecondary)
                    )
                }

                PrimaryLinearButton(onClick = state.onOpenProject) {
                    LinearText(
                        text = stringResource(Res.string.home_action_open_project),
                        color = LinearTheme.colors.TextPrimary,
                        style = LinearTheme.typography.label
                    )
                }
            }

            is ToolbarState.Workspace -> {
                WorkspaceStatusLabel(status = state.status)

                PrimaryLinearButton(onClick = state.onRunAnalysis) {
                    LinearText(
                        text = stringResource(Res.string.workspace_action_run_analysis),
                        color = LinearTheme.colors.TextPrimary,
                        style = LinearTheme.typography.label
                    )
                }
            }

            is ToolbarState.Settings -> {}

            is ToolbarState.OpenProjectWizard -> {
                PrimaryLinearButton(onClick = state.onConfirm) {
                    LinearText(
                        text = "Confirm",
                        color = LinearTheme.colors.TextPrimary,
                        style = LinearTheme.typography.label
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkspaceStatusLabel(status: WorkspaceToolbarStatus) {
    when (status) {
        is WorkspaceToolbarStatus.Analyzing -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(14.dp))
            LinearText(
                text = stringResource(Res.string.workspace_status_analyzing),
                style = LinearTheme.typography.label,
                color = LinearTheme.colors.TextTertiary
            )
        }

        is WorkspaceToolbarStatus.Completed -> LinearText(
            text = stringResource(Res.string.workspace_status_completed),
            style = LinearTheme.typography.label,
            color = LinearTheme.colors.TextTertiary
        )

        is WorkspaceToolbarStatus.Error -> LinearText(
            text = stringResource(Res.string.workspace_status_failed),
            style = LinearTheme.typography.label,
            color = LinearTheme.colors.ErrorRed
        )

        is WorkspaceToolbarStatus.Idle -> {}

        is WorkspaceToolbarStatus.AutoScoring -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(14.dp))
            LinearText(
                text = "Scoring: ${status.completed} / ${status.total}",
                style = LinearTheme.typography.label,
                color = LinearTheme.colors.TextTertiary
            )
        }
    }
}

@Composable
private fun ToolbarTab(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val textColor = when {
        isSelected -> LinearTheme.colors.TextPrimary
        isHovered -> LinearTheme.colors.TextSecondary
        else -> LinearTheme.colors.TextTertiary
    }

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(4.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp),
    ) {
        LinearText(
            text = title,
            style = LinearTheme.typography.label,
            color = textColor,
            modifier = Modifier.align(Alignment.Center)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .size(if (isSelected) 6.dp else 0.dp)
                .clip(CircleShape)
                .background(LinearTheme.colors.AccentViolet)
        )
    }
}

@Composable
fun IconCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(
                if (isHovered) LinearTheme.colors.ButtonBgSubtle
                else LinearTheme.colors.ButtonBgGhost
            )
            .border(1.dp, LinearTheme.colors.BorderStandard, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
