package com.rocky.weaver.feature.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.core.model.groupedByCoordinate
import com.rocky.weaver.feature.workspace.components.*
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.workspace_empty_call_graph
import com.rocky.weaver.resources.workspace_empty_dependency
import com.rocky.weaver.resources.workspace_empty_vulnerability
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WorkspaceScreen(
    projectPath: String,
    sourcePath: String,
    viewModel: WorkspaceViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(projectPath, sourcePath) {
        viewModel.processIntent(WorkspaceIntent.Init(projectPath, sourcePath))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LinearTheme.colors.MarketingBlack)
    ) {
        state.analysisProgress?.let {
            WorkspaceProgressBar(
                modifier = Modifier.fillMaxWidth()
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 32.dp)
        ) {
            when (state.selectedTab) {
                WorkspaceTab.Vulnerability -> WorkspaceTabContent(
                    data = state.vulnerabilityReport,
                    emptyMessage = stringResource(Res.string.workspace_empty_vulnerability)
                ) { report ->
                    VulnerabilityView(
                        report = report,
                        searchQuery = state.vulnerabilitySearchQuery,
                        filteredMatches = state.filteredVulnerabilityMatches ?: report.matches,
                        sortLevel = state.vulnerabilitySortLevel,
                        onSearchQueryChange = { query ->
                            viewModel.processIntent(WorkspaceIntent.VulnerabilitySearchQueryChanged(query))
                        },
                        onSortLevelChange = { level ->
                            viewModel.processIntent(WorkspaceIntent.VulnerabilitySortLevelChanged(level))
                        }
                    )
                }

                WorkspaceTab.CallGraph -> WorkspaceTabContent(
                    data = state.callGraphReport,
                    emptyMessage = stringResource(Res.string.workspace_empty_call_graph)
                ) { CallGraphView(report = it) }

                WorkspaceTab.Dependency -> WorkspaceTabContent(
                    data = state.dependencies.let { deps ->
                        when {
                            deps.isNullOrEmpty() -> null
                            else -> state.sortedGroupedDependencies
                                ?: deps.groupedByCoordinate()
                        }
                    },
                    emptyMessage = stringResource(Res.string.workspace_empty_dependency)
                ) { groupedDeps ->
                    DependencyView(
                        groupedDependencies = groupedDeps,
                        expandedDependencyKey = state.expandedDependencyKey,
                        searchQuery = state.dependencySearchQuery,
                        sortOrder = state.dependencySortOrder,
                        isScoringInProgress = state.autoScoringProgress != null,
                        onSearchQueryChange = { query ->
                            viewModel.processIntent(WorkspaceIntent.DependencySearchQueryChanged(query))
                        },
                        onSortOrderChange = { order ->
                            viewModel.processIntent(WorkspaceIntent.DependencySortOrderChanged(order))
                        },
                        onToggleDependency = { key ->
                            viewModel.processIntent(WorkspaceIntent.ToggleDependencyExpansion(key))
                        },
                        onReanalyzeDependency = { key ->
                            viewModel.processIntent(WorkspaceIntent.ReanalyzeDependency(key))
                        }
                    )
                }
            }
        }

        LogConsole(
            logs = state.logs,
            modifier = Modifier.fillMaxWidth().height(40.dp)
        )
    }
}


@Composable
private fun <T> WorkspaceTabContent(
    data: T?,
    emptyMessage: String,
    content: @Composable (T) -> Unit
) {
    if (data != null) content(data)
    else EmptyState(message = emptyMessage)
}

data class WorkspaceProgressSegment(
    val startFraction: Float,
    val endFraction: Float
)

fun workspaceProgressVisibleSegment(
    phase: Float,
    segmentWidthFraction: Float = 0.28f
): WorkspaceProgressSegment? {
    val safeWidth = segmentWidthFraction.coerceIn(0.05f, 1f)
    val normalizedPhase = phase.coerceIn(0f, 1f)
    val segmentStart = (-safeWidth) + ((1f + safeWidth) * normalizedPhase)
    val segmentEnd = segmentStart + safeWidth
    val visibleStart = segmentStart.coerceAtLeast(0f)
    val visibleEnd = segmentEnd.coerceAtMost(1f)
    if (visibleEnd <= visibleStart) {
        return null
    }
    return WorkspaceProgressSegment(
        startFraction = visibleStart,
        endFraction = visibleEnd
    )
}
