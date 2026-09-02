package com.rocky.weaver.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.core.model.ProjectStatus
import com.rocky.weaver.feature.home.component.EmptyState
import com.rocky.weaver.feature.home.component.ProjectCard
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.home_empty_search
import com.rocky.weaver.resources.home_subtitle_manage_codebases
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    onNavigateToWorkspace: (String, String) -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.NavigateToWorkspace ->
                    onNavigateToWorkspace(effect.project.projectPath, effect.project.sourcePath)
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
        if (state.projects.isEmpty()) {
            EmptyState()
        } else if (state.filteredProjects.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LinearText(
                    text = stringResource(Res.string.home_empty_search),
                    color = LinearTheme.colors.TextTertiary,
                    style = LinearTheme.typography.body
                )
            }
        } else {
            LinearText(
                text = stringResource(Res.string.home_subtitle_manage_codebases),
                style = LinearTheme.typography.body,
                color = LinearTheme.colors.TextTertiary
            )

            Spacer(Modifier.height(32.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(state.filteredProjects) { project ->
                    ProjectCard(
                        project = project,
                        onClick = {
                            if (project.status == ProjectStatus.READY) {
                                viewModel.processIntent(HomeIntent.NavigateToWorkspace(project))
                            }
                        },
                        onDelete = { viewModel.processIntent(HomeIntent.DeleteProject(it)) },
                        onRecreateDb = { viewModel.processIntent(HomeIntent.RecreateDatabase(it)) }
                    )
                }
            }
        }
    }
}