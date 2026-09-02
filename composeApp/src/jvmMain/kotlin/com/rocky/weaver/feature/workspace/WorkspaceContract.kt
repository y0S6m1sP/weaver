package com.rocky.weaver.feature.workspace

import androidx.compose.runtime.Immutable
import com.rocky.weaver.core.service.ScoringProgress
import com.rocky.weaver.core.model.CallGraphReport
import com.rocky.weaver.core.model.DependencyHealthSummary
import com.rocky.weaver.core.model.GroupedDependency
import com.rocky.weaver.core.model.VulnerabilityMatch
import com.rocky.weaver.core.model.VulnerabilityReport

enum class VulnerabilitySortLevel { None, Level1First, Level2First, Level3First }

enum class DependencySortOrder { Alphabetical, ScoreHighToLow, ScoreLowToHigh }

sealed interface WorkspaceIntent {
    data class Init(val projectPath: String, val sourcePath: String) : WorkspaceIntent
    data object RunAnalysis : WorkspaceIntent
    data class SelectTab(val tab: WorkspaceTab) : WorkspaceIntent
    data object CheckReachabilityAll : WorkspaceIntent
    data class ToggleDependencyExpansion(val dependencyKey: String) : WorkspaceIntent
    data class ReanalyzeDependency(val dependencyKey: String) : WorkspaceIntent
    data class VulnerabilitySearchQueryChanged(val query: String) : WorkspaceIntent
    data class VulnerabilitySortLevelChanged(val level: VulnerabilitySortLevel) : WorkspaceIntent
    data class DependencySearchQueryChanged(val query: String) : WorkspaceIntent
    data class DependencySortOrderChanged(val order: DependencySortOrder) : WorkspaceIntent
}

enum class WorkspaceTab(val title: String) {
    Vulnerability("Vulnerability"),
    CallGraph("Call Graph"),
    Dependency("Dependency")
}

@Immutable
data class WorkspaceState(
    val projectPath: String = "",
    val sourcePath: String = "",
    val status: WorkspaceStatus = WorkspaceStatus.Idle,
    val logs: List<String> = emptyList(),
    val callGraphReport: CallGraphReport? = null,
    val dependencies: List<DependencyHealthSummary>? = null,
    val expandedDependencyKey: String? = null,
    val vulnerabilityReport: VulnerabilityReport? = null,
    val vulnerabilitySearchQuery: String = "",
    val vulnerabilitySortLevel: VulnerabilitySortLevel = VulnerabilitySortLevel.None,
    val filteredVulnerabilityMatches: List<VulnerabilityMatch>? = null,
    val dependencySearchQuery: String = "",
    val dependencySortOrder: DependencySortOrder = DependencySortOrder.ScoreHighToLow,
    val sortedGroupedDependencies: List<GroupedDependency>? = null,
    val analysisProgress: WorkspaceAnalysisProgress? = null,
    val selectedTab: WorkspaceTab = WorkspaceTab.Vulnerability,
    val autoScoringProgress: ScoringProgress? = null
)

sealed interface WorkspaceStatus {
    data object Idle : WorkspaceStatus
    data object Analyzing : WorkspaceStatus
    data object Completed : WorkspaceStatus
    data class Error(val message: String) : WorkspaceStatus
}

enum class WorkspaceAnalysisPhase(
    val label: String,
    val fraction: Float
) {
    PREPARING("Preparing analysis", 0.12f),
    PREREQUISITES("Analyzing call graph and dependencies", 0.42f),
    VULNERABILITY("Analyzing vulnerabilities", 0.72f),
    REACHABILITY("Checking reachability", 0.9f)
}

@Immutable
data class WorkspaceAnalysisProgress(
    val label: String,
    val fraction: Float
)

fun resolveDependencyExpansion(currentKey: String?, clickedKey: String): String? =
    if (currentKey == clickedKey) null else clickedKey

fun workspaceAnalysisProgress(phase: WorkspaceAnalysisPhase): WorkspaceAnalysisProgress =
    WorkspaceAnalysisProgress(
        label = phase.label,
        fraction = phase.fraction
    )

fun resetWorkspaceStateForInit(
    currentState: WorkspaceState,
    projectPath: String,
    sourcePath: String
): WorkspaceState = currentState.copy(
    projectPath = projectPath,
    sourcePath = sourcePath,
    status = WorkspaceStatus.Idle,
    logs = emptyList(),
    callGraphReport = null,
    dependencies = null,
    expandedDependencyKey = null,
    vulnerabilityReport = null,
    vulnerabilitySearchQuery = "",
    vulnerabilitySortLevel = VulnerabilitySortLevel.None,
    filteredVulnerabilityMatches = null,
    dependencySearchQuery = "",
    dependencySortOrder = DependencySortOrder.ScoreHighToLow,
    sortedGroupedDependencies = null,
    analysisProgress = null
)

fun workspaceStateWithDependencies(
    currentState: WorkspaceState,
    dependencies: List<DependencyHealthSummary>
): WorkspaceState = currentState.copy(
    dependencies = dependencies,
    expandedDependencyKey = currentState.expandedDependencyKey
        ?.takeIf { key -> dependencies.any { it.dependencyKey == key } }
)

fun WorkspaceState.withFailure(
    message: String,
    clear: WorkspaceState.() -> WorkspaceState = { this }
): WorkspaceState = clear().copy(logs = logs + message)
