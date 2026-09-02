package com.rocky.weaver.feature.workspace

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class WorkspaceKey(val projectPath: String, val sourcePath: String) : NavKey
