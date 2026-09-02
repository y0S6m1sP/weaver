package com.rocky.weaver.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.core.model.ToolType
import com.rocky.weaver.feature.settings.component.ToolStatus
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.settings_tool_codeql
import com.rocky.weaver.resources.settings_tool_gradle
import com.rocky.weaver.resources.settings_tool_grype
import com.rocky.weaver.resources.settings_tool_maven
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LinearTheme.colors.MarketingBlack)
            .padding(horizontal = 48.dp, vertical = 32.dp),
    ) {
        LinearText(
            "Configure external tools used by Weaver",
            style = LinearTheme.typography.body,
            color = LinearTheme.colors.TextTertiary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ToolStatus(
                toolName = stringResource(Res.string.settings_tool_codeql),
                currentPath = state.codeqlPath,
                validationResult = state.codeqlValidation,
                onClick = { viewModel.processIntent(SettingsIntent.PickToolPath(ToolType.CODEQL)) }
            )

            ToolStatus(
                toolName = stringResource(Res.string.settings_tool_gradle),
                currentPath = state.gradlePath,
                validationResult = state.gradleValidation,
                onClick = { viewModel.processIntent(SettingsIntent.PickToolPath(ToolType.GRADLE)) }
            )

            ToolStatus(
                toolName = stringResource(Res.string.settings_tool_maven),
                currentPath = state.mavenPath,
                validationResult = state.mavenValidation,
                onClick = { viewModel.processIntent(SettingsIntent.PickToolPath(ToolType.MAVEN)) }
            )

            ToolStatus(
                toolName = stringResource(Res.string.settings_tool_grype),
                currentPath = state.grypePath,
                validationResult = state.grypeValidation,
                onClick = { viewModel.processIntent(SettingsIntent.PickToolPath(ToolType.GRYPE)) }
            )
        }
    }
}
