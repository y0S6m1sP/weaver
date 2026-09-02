package com.rocky.weaver.app

import androidx.compose.runtime.*
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.rocky.weaver.core.designsystem.components.AppShell
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.components.ToolbarState
import com.rocky.weaver.core.designsystem.components.WorkspaceToolbarStatus
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.feature.home.HomeIntent
import com.rocky.weaver.feature.home.HomeKey
import com.rocky.weaver.feature.home.HomeScreen
import com.rocky.weaver.feature.home.HomeViewModel
import com.rocky.weaver.feature.home.OpenProjectWizardKey
import com.rocky.weaver.feature.openprojectwizard.OpenProjectWizardIntent
import com.rocky.weaver.feature.openprojectwizard.OpenProjectWizardScreen
import com.rocky.weaver.feature.openprojectwizard.OpenProjectWizardViewModel
import com.rocky.weaver.feature.settings.SettingsKey
import com.rocky.weaver.feature.settings.SettingsScreen
import com.rocky.weaver.feature.workspace.*
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.unknown_route
import com.rocky.weaver.resources.workspace_default_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App(
    backStack: List<Any>,
    onNavigate: (Any) -> Unit,
    onBack: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    when (backStack.lastOrNull()) {
        is WorkspaceKey -> WorkspaceNavEntry(backStack, onBack)
        is SettingsKey -> SettingsNavEntry(backStack, onBack)
        is OpenProjectWizardKey -> OpenProjectWizardNavEntry(backStack, onBack)
        else -> HomeNavEntry(backStack, onBack, onNavigate, onNavigateToSettings)
    }
}

@Composable
private fun WorkspaceNavEntry(backStack: List<Any>, onBack: () -> Unit) {
    val workspaceVm: WorkspaceViewModel = koinViewModel()
    val workspaceState by workspaceVm.state.collectAsState()

    val tabTitles = WorkspaceTab.entries.map { it.title }
    val tabIndex = WorkspaceTab.entries.indexOf(workspaceState.selectedTab)

    val workspaceStatus = workspaceState.autoScoringProgress?.let {
        WorkspaceToolbarStatus.AutoScoring(it.completed, it.total)
    } ?: when (workspaceState.status) {
        is WorkspaceStatus.Analyzing -> WorkspaceToolbarStatus.Analyzing
        is WorkspaceStatus.Completed -> WorkspaceToolbarStatus.Completed
        is WorkspaceStatus.Error -> WorkspaceToolbarStatus.Error(
            (workspaceState.status as WorkspaceStatus.Error).message
        )
        is WorkspaceStatus.Idle -> WorkspaceToolbarStatus.Idle
    }

    val toolbarState = ToolbarState.Workspace(
        projectName = workspaceState.projectPath.split("/").lastOrNull { it.isNotEmpty() }
            ?: stringResource(Res.string.workspace_default_title),
        status = workspaceStatus,
        selectedTab = tabIndex.coerceAtLeast(0),
        tabTitles = tabTitles,
        onBack = onBack,
        onRunAnalysis = { workspaceVm.processIntent(WorkspaceIntent.RunAnalysis) },
        onTabSelected = { workspaceVm.processIntent(WorkspaceIntent.SelectTab(WorkspaceTab.entries[it])) }
    )

    AppShell(toolbarState = toolbarState) {
        NavDisplay(
            backStack = backStack,
            onBack = onBack,
            entryProvider = { key ->
                when (key) {
                    is WorkspaceKey -> NavEntry(key) {
                        WorkspaceScreen(
                            projectPath = key.projectPath,
                            sourcePath = key.sourcePath,
                            viewModel = workspaceVm
                        )
                    }
                    else -> NavEntry(Unit) {}
                }
            }
        )
    }
}

@Composable
private fun SettingsNavEntry(backStack: List<Any>, onBack: () -> Unit) {
    AppShell(toolbarState = ToolbarState.Settings(onBack = onBack)) {
        NavDisplay(
            backStack = backStack,
            onBack = onBack,
            entryProvider = { key ->
                when (key) {
                    is SettingsKey -> NavEntry(key) { SettingsScreen() }
                    else -> NavEntry(Unit) {}
                }
            }
        )
    }
}

@Composable
private fun OpenProjectWizardNavEntry(backStack: List<Any>, onBack: () -> Unit) {
    val homeVm: HomeViewModel = koinViewModel()
    val wizardVm: OpenProjectWizardViewModel = koinViewModel()

    AppShell(
        toolbarState = ToolbarState.OpenProjectWizard(
            onBack = onBack,
            onConfirm = { wizardVm.processIntent(OpenProjectWizardIntent.Confirm) }
        )
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = onBack,
            entryProvider = { key ->
                when (key) {
                    is OpenProjectWizardKey -> NavEntry(key) {
                        OpenProjectWizardScreen(
                            onConfirm = { projectPath, javaPath ->
                                homeVm.processIntent(HomeIntent.OpenProject(projectPath, javaPath))
                                onBack()
                            },
                            viewModel = wizardVm
                        )
                    }
                    else -> NavEntry(Unit) {}
                }
            }
        )
    }
}

@Composable
private fun HomeNavEntry(
    backStack: List<Any>,
    onBack: () -> Unit,
    onNavigate: (Any) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val homeVm: HomeViewModel = koinViewModel()
    val homeState by homeVm.state.collectAsState()

    var searchQuery by remember { mutableStateOf(homeState.searchQuery) }
    LaunchedEffect(homeState.searchQuery) {
        if (searchQuery != homeState.searchQuery) searchQuery = homeState.searchQuery
    }

    val toolbarState = ToolbarState.Home(
        searchQuery = searchQuery,
        onSearchChange = { q ->
            searchQuery = q
            homeVm.processIntent(HomeIntent.SearchQueryChanged(q))
        },
        onOpenProject = { onNavigate(OpenProjectWizardKey) },
        onNavigateToSettings = onNavigateToSettings
    )

    AppShell(toolbarState = toolbarState) {
        NavDisplay(
            backStack = backStack,
            onBack = onBack,
            entryProvider = { key ->
                when (key) {
                    is HomeKey -> NavEntry(key) {
                        HomeScreen(
                            onNavigateToWorkspace = { project, source ->
                                onNavigate(WorkspaceKey(project, source))
                            },
                            viewModel = homeVm
                        )
                    }
                    else -> NavEntry(Unit) {
                        LinearText(
                            stringResource(Res.string.unknown_route, key.toString()),
                            color = LinearTheme.colors.TextPrimary
                        )
                    }
                }
            }
        )
    }
}
