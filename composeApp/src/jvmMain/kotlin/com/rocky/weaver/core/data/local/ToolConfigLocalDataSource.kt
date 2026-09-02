package com.rocky.weaver.core.data.local

import java.util.prefs.Preferences

class ToolConfigLocalDataSource {
    private val prefs = Preferences.userNodeForPackage(ToolConfigLocalDataSource::class.java)

    var codeqlPath: String
        get() = prefs.get(KEY_CODEQL_PATH, null) ?: detectCodeQL()
        set(value) {
            prefs.put(KEY_CODEQL_PATH, value)
        }

    var gradlePath: String
        get() = prefs.get(KEY_GRADLE_PATH, null) ?: detectGradle()
        set(value) {
            prefs.put(KEY_GRADLE_PATH, value)
        }

    var mavenPath: String
        get() = prefs.get(KEY_MAVEN_PATH, null) ?: detectMaven()
        set(value) {
            prefs.put(KEY_MAVEN_PATH, value)
        }

    var grypePath: String
        get() = prefs.get(KEY_GRYPE_PATH, null) ?: detectGrype()
        set(value) {
            prefs.put(KEY_GRYPE_PATH, value)
        }

    private fun detectCodeQL(): String {
        return findTool(
            relativePath = "codeql/codeql",
            windowsName = "codeql.cmd"
        ) ?: "codeql"
    }

    private fun detectGradle(): String {
        return findTool(
            relativePath = "gradle/bin/gradle",
            windowsName = "gradle.bat"
        ) ?: "gradle"
    }

    private fun detectMaven(): String {
        return findTool(
            relativePath = "maven/bin/mvn",
            windowsName = "mvn.cmd"
        ) ?: "mvn"
    }

    private fun detectGrype(): String {
        return findTool(
            relativePath = "grype/grype",
            windowsName = "grype.exe"
        ) ?: "grype"
    }

    private fun findTool(relativePath: String, windowsName: String? = null): String? {
        val os = System.getProperty("os.name").lowercase()
        val isWindows = os.contains("win")
        
        val finalRelativePath = if (isWindows && windowsName != null) {
            val parent = java.io.File(relativePath).parent
            if (parent != null) "$parent/$windowsName" else windowsName
        } else {
            relativePath
        }

        // Bundled resources (compose.application.resources.dir)
        val resourcesDir = System.getProperty("compose.application.resources.dir")
        if (resourcesDir != null) {
            val bundledTool = java.io.File(resourcesDir, finalRelativePath)
            if (bundledTool.exists() && bundledTool.canExecute()) {
                return bundledTool.absolutePath
            }
        }
        
        // Local tools folder (development environment)
        val localToolUp = java.io.File("../tools", finalRelativePath)
        if (localToolUp.exists()) {
            return localToolUp.absolutePath
        }

        return null
    }

    companion object {
        private const val KEY_CODEQL_PATH = "codeql_path"
        private const val KEY_GRADLE_PATH = "gradle_path"
        private const val KEY_MAVEN_PATH = "maven_path"
        private const val KEY_GRYPE_PATH = "grype_path"
    }
}
