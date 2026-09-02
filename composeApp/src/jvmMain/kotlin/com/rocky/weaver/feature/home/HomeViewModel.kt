package com.rocky.weaver.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rocky.weaver.core.domain.usecase.DeleteProjectUseCase
import com.rocky.weaver.core.domain.usecase.GetProjectsUseCase
import com.rocky.weaver.core.domain.usecase.OpenProjectUseCase
import com.rocky.weaver.core.domain.usecase.PickDirectoryUseCase
import com.rocky.weaver.core.domain.usecase.RecreateDatabaseUseCase
import com.rocky.weaver.core.model.Project
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getProjectsUseCase: GetProjectsUseCase,
    private val openProjectUseCase: OpenProjectUseCase,
    private val deleteProjectUseCase: DeleteProjectUseCase,
    private val recreateDatabaseUseCase: RecreateDatabaseUseCase,
    private val pickDirectoryUseCase: PickDirectoryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effect = Channel<HomeEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        observeProjects()
    }

    private fun observeProjects() {
        viewModelScope.launch {
            getProjectsUseCase().collect { projects ->
                _state.update {
                    it.copy(
                        projects = projects,
                        filteredProjects = projects.filterByQuery(it.searchQuery)
                    )
                }
            }
        }
    }

    fun processIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.OpenProject -> {
                viewModelScope.launch { openProjectUseCase(intent.path, intent.javaVersionPath) }
            }

            is HomeIntent.SearchQueryChanged -> {
                _state.update {
                    it.copy(
                        searchQuery = intent.query,
                        filteredProjects = it.projects.filterByQuery(intent.query)
                    )
                }
            }

            is HomeIntent.NavigateToWorkspace -> {
                intent.project?.projectPath ?: return
                sendEffect(HomeEffect.NavigateToWorkspace(intent.project))
            }

            is HomeIntent.DeleteProject -> {
                viewModelScope.launch { deleteProjectUseCase(intent.project) }
            }

            is HomeIntent.RecreateDatabase -> {
                viewModelScope.launch { recreateDatabaseUseCase(intent.project) }
            }

            HomeIntent.PickProjectDirectory -> {
                viewModelScope.launch {
                    val path = pickDirectoryUseCase("Select Project Directory")
                    if (path != null) processIntent(HomeIntent.OpenProject(path, null))
                }
            }
        }
    }

    private fun sendEffect(effect: HomeEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }

    private fun List<Project>.filterByQuery(query: String) =
        if (query.isBlank()) this else filter { it.name.contains(query, ignoreCase = true) }
}
