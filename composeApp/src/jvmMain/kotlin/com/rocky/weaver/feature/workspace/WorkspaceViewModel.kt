package com.rocky.weaver.feature.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.domain.result.getOrNull
import com.rocky.weaver.core.domain.result.onFailure
import com.rocky.weaver.core.domain.result.onSuccess
import com.rocky.weaver.core.service.DependencyAutoScoringService
import com.rocky.weaver.core.model.DependencyAnalysisStatus
import com.rocky.weaver.core.model.DependencyHealthSummary
import com.rocky.weaver.core.model.GroupedDependency
import com.rocky.weaver.core.model.VulnerabilityMatch
import com.rocky.weaver.core.model.coordinateText
import com.rocky.weaver.core.model.groupedByCoordinate
import com.rocky.weaver.core.model.toDependencyInfo
import com.rocky.weaver.core.domain.usecase.AnalyzeDependencyUseCase
import com.rocky.weaver.core.domain.usecase.CheckAllReachabilityUseCase
import com.rocky.weaver.core.domain.usecase.GenerateDependencyTreeUseCase
import com.rocky.weaver.core.domain.usecase.LoadCallGraphUseCase
import com.rocky.weaver.core.domain.usecase.LoadProjectReportsUseCase
import com.rocky.weaver.core.domain.usecase.RunCallGraphUseCase
import com.rocky.weaver.core.domain.usecase.RunVulnerabilityScanUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class WorkspaceViewModel(
    private val runCallGraphUseCase: RunCallGraphUseCase,
    private val generateDependencyTreeUseCase: GenerateDependencyTreeUseCase,
    private val runVulnerabilityScanUseCase: RunVulnerabilityScanUseCase,
    private val loadCallGraphUseCase: LoadCallGraphUseCase,
    private val checkAllReachabilityUseCase: CheckAllReachabilityUseCase,
    private val loadProjectReportsUseCase: LoadProjectReportsUseCase,
    private val analyzeDependencyUseCase: AnalyzeDependencyUseCase,
    private val scoringService: DependencyAutoScoringService
) : ViewModel() {

    private val _state = MutableStateFlow(WorkspaceState())
    val state = _state.asStateFlow()

    fun processIntent(intent: WorkspaceIntent) {
        when (intent) {
            is WorkspaceIntent.Init -> {
                _state.update { currentState ->
                    resetWorkspaceStateForInit(
                        currentState = currentState,
                        projectPath = intent.projectPath,
                        sourcePath = intent.sourcePath
                    )
                }
                scoringService.cancel()
                startProgressCollection()
                loadReport()
                scoringService.start(intent.projectPath)
            }

            WorkspaceIntent.RunAnalysis -> runAnalysis()

            is WorkspaceIntent.SelectTab -> {
                _state.update { it.copy(selectedTab = intent.tab) }
            }

            WorkspaceIntent.CheckReachabilityAll -> checkAllReachability()
            is WorkspaceIntent.ToggleDependencyExpansion -> toggleDependencyExpansion(intent.dependencyKey)
            is WorkspaceIntent.ReanalyzeDependency -> reanalyzeDependency(intent.dependencyKey)
            is WorkspaceIntent.VulnerabilitySearchQueryChanged -> {
                val query = intent.query
                val matches = state.value.vulnerabilityReport?.matches ?: emptyList()
                val level = state.value.vulnerabilitySortLevel
                _state.update {
                    it.copy(
                        vulnerabilitySearchQuery = query,
                        filteredVulnerabilityMatches = matches.filterByVulnerabilityQuery(query).sortByLevel(level)
                    )
                }
            }

            is WorkspaceIntent.VulnerabilitySortLevelChanged -> {
                val matches = state.value.vulnerabilityReport?.matches ?: emptyList()
                val query = state.value.vulnerabilitySearchQuery
                _state.update {
                    it.copy(
                        vulnerabilitySortLevel = intent.level,
                        filteredVulnerabilityMatches = matches.filterByVulnerabilityQuery(query).sortByLevel(intent.level)
                    )
                }
            }

            is WorkspaceIntent.DependencySearchQueryChanged -> {
                val deps = state.value.dependencies ?: emptyList()
                _state.update {
                    it.copy(
                        dependencySearchQuery = intent.query,
                        sortedGroupedDependencies = deps.toSortedGrouped(intent.query, it.dependencySortOrder)
                    )
                }
            }

            is WorkspaceIntent.DependencySortOrderChanged -> {
                val deps = state.value.dependencies ?: emptyList()
                _state.update {
                    it.copy(
                        dependencySortOrder = intent.order,
                        sortedGroupedDependencies = deps.toSortedGrouped(it.dependencySearchQuery, intent.order)
                    )
                }
            }
        }
    }

    private var reportJob: Job? = null
    private var dependencyJob: Job? = null
    private var progressJob: Job? = null

    private fun startProgressCollection() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            scoringService.progress.collect { progress ->
                _state.update { it.copy(autoScoringProgress = progress) }
            }
        }
    }

    private fun loadReport(forceDependencyRefresh: Boolean = false, startScoringAfterSync: Boolean = false) {
        val currentPath = state.value.projectPath
        if (currentPath.isBlank()) return

        reportJob?.cancel()
        reportJob = viewModelScope.launch {
            val reports = loadProjectReportsUseCase(currentPath, forceDependencyRefresh)

            if (startScoringAfterSync) scoringService.start(currentPath)

            reports.callGraphReport
                .onSuccess { report -> _state.update { it.copy(callGraphReport = report) } }
                .onFailure { error -> _state.update { it.withFailure("Call graph load error: ${error.message}") { copy(callGraphReport = null) } } }

            reports.syncResult.onFailure { error ->
                _state.update { it.copy(logs = it.logs + "Dependency page sync error: ${error.message}") }
            }

            dependencyJob?.cancel()
            dependencyJob = launch {
                reports.dependenciesFlow.collect { depResult ->
                    depResult
                        .onSuccess { dependencies ->
                            _state.update { currentState ->
                                workspaceStateWithDependencies(currentState, dependencies).let { next ->
                                    next.copy(
                                        sortedGroupedDependencies = dependencies.toSortedGrouped(
                                            next.dependencySearchQuery,
                                            next.dependencySortOrder
                                        )
                                    )
                                }
                            }
                        }
                        .onFailure { error -> _state.update { it.withFailure("Dependency page observe error: ${error.message}") { copy(dependencies = null, expandedDependencyKey = null) } } }
                }
            }

            launch {
                reports.vulnerabilityFlow.collect { vulnResult ->
                    vulnResult
                        .onSuccess { report ->
                            _state.update {
                                val query = it.vulnerabilitySearchQuery
                                val level = it.vulnerabilitySortLevel
                                it.copy(
                                    vulnerabilityReport = report,
                                    filteredVulnerabilityMatches = report.matches
                                        .filterByVulnerabilityQuery(query)
                                        .sortByLevel(level)
                                )
                            }
                        }
                        .onFailure { error -> _state.update { it.withFailure("Vulnerability report load error: ${error.message}") { copy(vulnerabilityReport = null) } } }
                }
            }
        }
    }

    private fun toggleDependencyExpansion(dependencyKey: String) {
        val currentPath = state.value.projectPath
        if (currentPath.isBlank()) return

        val nextKey = resolveDependencyExpansion(
            currentKey = state.value.expandedDependencyKey,
            clickedKey = dependencyKey
        )

        if (nextKey == null) {
            _state.update { it.copy(expandedDependencyKey = null) }
            return
        }

        val dependency = state.value.dependencies
            ?.firstOrNull { it.dependencyKey == dependencyKey }
            ?: run {
                _state.update { it.copy(logs = it.logs + "Dependency metadata not found for $dependencyKey.") }
                return
            }

        _state.update { it.copy(expandedDependencyKey = nextKey) }

        if (dependency.detail != null || dependency.analysisStatus == DependencyAnalysisStatus.ANALYZED) return
        if (dependency.analysisStatus == DependencyAnalysisStatus.LOADING) return

        viewModelScope.launch {
            analyzeDependencyUseCase(currentPath, dependencyKey, dependency.toDependencyInfo())
                .onFailure { error ->
                    _state.update { it.copy(logs = it.logs + "Dependency detail load error: ${error.message}") }
                }
        }
    }

    private fun runAnalysis() {
        val currentPath = state.value.projectPath
        val sourcePath = state.value.sourcePath
        if (currentPath.isBlank()) return

        scoringService.cancel()

        viewModelScope.launch {
            _state.update {
                it.copy(
                    status = WorkspaceStatus.Analyzing,
                    analysisProgress = workspaceAnalysisProgress(WorkspaceAnalysisPhase.PREPARING),
                    logs = listOf("Starting workspace analysis for $currentPath...")
                )
            }

            val result = executeWorkspaceAnalysis(currentPath, sourcePath)

            result.onSuccess { message ->
                _state.update {
                    it.copy(
                        status = WorkspaceStatus.Completed,
                        analysisProgress = null,
                        logs = it.logs + "Success: $message"
                    )
                }
                loadReport(forceDependencyRefresh = true, startScoringAfterSync = true)
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        status = WorkspaceStatus.Error(error.message),
                        analysisProgress = null,
                        logs = it.logs + "Error: ${error.message}"
                    )
                }
            }
        }
    }

    private suspend fun executeWorkspaceAnalysis(
        projectPath: String,
        sourcePath: String
    ): Result<String, com.rocky.weaver.core.domain.error.AnalysisError> = supervisorScope {
        updateAnalysisProgress(WorkspaceAnalysisPhase.PREREQUISITES)
        val callGraphDeferred = async { runCallGraphUseCase(projectPath) }
        val dependencyDeferred = async { generateDependencyTreeUseCase(sourcePath, projectPath) }
        val callGraphResult = callGraphDeferred.await()
        if (callGraphResult is Result.Failure) return@supervisorScope callGraphResult
        val dependencyResult = dependencyDeferred.await()
        if (dependencyResult is Result.Failure) return@supervisorScope dependencyResult

        updateAnalysisProgress(WorkspaceAnalysisPhase.VULNERABILITY)
        val vulnerabilityResult = runVulnerabilityScanUseCase(projectPath)
        if (vulnerabilityResult is Result.Failure) return@supervisorScope vulnerabilityResult

        updateAnalysisProgress(WorkspaceAnalysisPhase.REACHABILITY)
        val callGraph = loadCallGraphUseCase(projectPath).getOrNull()
        val reachabilityResult = checkAllReachabilityUseCase(projectPath, callGraph)
        if (reachabilityResult is Result.Failure) return@supervisorScope reachabilityResult

        Result.Success("Call graph, dependency, vulnerability, and reachability analysis completed.")
    }

    private fun reanalyzeDependency(dependencyKey: String) {
        val currentPath = state.value.projectPath
        if (currentPath.isBlank()) return
        val dependency = state.value.dependencies
            ?.firstOrNull { it.dependencyKey == dependencyKey }
            ?: return

        viewModelScope.launch {
            analyzeDependencyUseCase(currentPath, dependencyKey, dependency.toDependencyInfo())
                .onFailure { error ->
                    _state.update { it.copy(logs = it.logs + "Reanalyze error for $dependencyKey: ${error.message}") }
                }
        }
    }

    private fun checkAllReachability() {
        val currentPath = state.value.projectPath
        if (currentPath.isBlank()) return

        viewModelScope.launch {
            updateAnalysisProgress(WorkspaceAnalysisPhase.REACHABILITY)
            val callGraph = loadCallGraphUseCase(currentPath).getOrNull()
            checkAllReachabilityUseCase(currentPath, callGraph)
                .onSuccess {
                    _state.update {
                        it.copy(
                            status = WorkspaceStatus.Completed,
                            analysisProgress = null,
                            logs = it.logs + "Reachability check complete for all vulnerabilities."
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            status = WorkspaceStatus.Error(error.message),
                            analysisProgress = null,
                            logs = it.logs + "Reachability Check Error: ${error.message}"
                        )
                    }
                }
        }
    }

    private fun List<VulnerabilityMatch>.filterByVulnerabilityQuery(query: String) =
        if (query.isBlank()) this
        else filter {
            it.vulnerability.id.contains(query, ignoreCase = true) ||
            it.artifact.name.contains(query, ignoreCase = true)
        }

    private fun List<VulnerabilityMatch>.sortByLevel(level: VulnerabilitySortLevel): List<VulnerabilityMatch> =
        when (level) {
            VulnerabilitySortLevel.None -> this
            VulnerabilitySortLevel.Level3First -> sortedByDescending { it.reachabilityLevel }
            VulnerabilitySortLevel.Level2First -> sortedWith(
                compareByDescending<VulnerabilityMatch> { it.reachabilityLevel == 2 }
                    .thenByDescending { it.reachabilityLevel }
            )
            VulnerabilitySortLevel.Level1First -> sortedBy { it.reachabilityLevel }
        }

    private fun List<DependencyHealthSummary>.toSortedGrouped(
        query: String,
        order: DependencySortOrder
    ): List<GroupedDependency> {
        val grouped = groupedByCoordinate()
        val filtered = if (query.isBlank()) grouped
            else grouped.filter {
                it.representative.name.contains(query, ignoreCase = true) ||
                it.representative.coordinateText().contains(query, ignoreCase = true)
            }
        return when (order) {
            DependencySortOrder.Alphabetical -> filtered
            DependencySortOrder.ScoreHighToLow ->
                filtered.sortedByDescending { it.representative.overallScore ?: -1 }
            DependencySortOrder.ScoreLowToHigh ->
                filtered.sortedBy { it.representative.overallScore ?: Int.MAX_VALUE }
        }
    }

    private fun updateAnalysisProgress(phase: WorkspaceAnalysisPhase) {
        val progress = workspaceAnalysisProgress(phase)
        _state.update {
            it.copy(
                status = WorkspaceStatus.Analyzing,
                analysisProgress = progress,
                logs = it.logs + progress.label
            )
        }
    }
}
