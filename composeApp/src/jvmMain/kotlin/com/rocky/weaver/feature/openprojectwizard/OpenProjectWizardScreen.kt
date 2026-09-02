package com.rocky.weaver.feature.openprojectwizard

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.feature.openprojectwizard.component.PathPicker
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OpenProjectWizardScreen(
    onConfirm: (String, String?) -> Unit,
    viewModel: OpenProjectWizardViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        viewModel.processIntent(OpenProjectWizardIntent.Reset)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is OpenProjectWizardEffect.Confirm -> onConfirm(effect.projectPath, effect.javaVersionPath)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LinearTheme.colors.MarketingBlack)
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
            .padding(horizontal = 48.dp, vertical = 32.dp)
    ) {
        LinearText(
            text = "Select the project directory and optionally specify the Java version path to be used for compiling the CodeQL database.",
            style = LinearTheme.typography.body,
            color = LinearTheme.colors.TextTertiary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PathPicker(
                modifier = Modifier.weight(1f),
                title = "Source Path",
                path = state.projectPath,
                placeholder = "Click to select source directory",
                isDetail = true,
                onClick = { viewModel.processIntent(OpenProjectWizardIntent.PickProjectDirectory) }
            )

            PathPicker(
                modifier = Modifier.weight(1f),
                title = "Java Version (Optional)",
                path = state.javaVersionPath,
                placeholder = "Click to select Java Home directory",
                onClick = { viewModel.processIntent(OpenProjectWizardIntent.PickJavaVersionDirectory) }
            )
        }
    }
}
