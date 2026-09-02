package com.rocky.weaver.feature.home

import com.rocky.weaver.core.model.Project

data class HomeState(
    val projects: List<Project> = emptyList(),
    val filteredProjects: List<Project> = emptyList(),
    val searchQuery: String = ""
)

sealed interface HomeIntent {
    data class OpenProject(val path: String, val javaVersionPath: String?) : HomeIntent
    data class SearchQueryChanged(val query: String) : HomeIntent
    data class NavigateToWorkspace(val project: Project? = null) : HomeIntent
    data class DeleteProject(val project: Project) : HomeIntent
    data class RecreateDatabase(val project: Project) : HomeIntent
    data object PickProjectDirectory : HomeIntent
}

sealed interface HomeEffect {
    data class NavigateToWorkspace(val project: Project) : HomeEffect
}
