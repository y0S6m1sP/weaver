package com.rocky.weaver.core.data.repository

import com.rocky.weaver.core.data.local.ToolConfigLocalDataSource
import com.rocky.weaver.core.domain.repository.ToolConfigRepository

class DefaultToolConfigRepository(
    private val dataSource: ToolConfigLocalDataSource
) : ToolConfigRepository {

    override fun getCodeQLPath(): String = dataSource.codeqlPath
    override fun setCodeQLPath(path: String) { dataSource.codeqlPath = path }

    override fun getGradlePath(): String = dataSource.gradlePath
    override fun setGradlePath(path: String) { dataSource.gradlePath = path }

    override fun getMavenPath(): String = dataSource.mavenPath
    override fun setMavenPath(path: String) { dataSource.mavenPath = path }

    override fun getGrypePath(): String = dataSource.grypePath
    override fun setGrypePath(path: String) { dataSource.grypePath = path }
}
