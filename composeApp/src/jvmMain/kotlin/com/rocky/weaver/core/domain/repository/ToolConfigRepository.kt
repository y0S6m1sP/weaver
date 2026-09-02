package com.rocky.weaver.core.domain.repository

interface ToolConfigRepository {
    fun getCodeQLPath(): String
    fun setCodeQLPath(path: String)
    fun getGradlePath(): String
    fun setGradlePath(path: String)
    fun getMavenPath(): String
    fun setMavenPath(path: String)
    fun getGrypePath(): String
    fun setGrypePath(path: String)
}
