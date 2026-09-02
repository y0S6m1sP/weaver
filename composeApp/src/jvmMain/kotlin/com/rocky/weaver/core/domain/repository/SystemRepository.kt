package com.rocky.weaver.core.domain.repository

interface SystemRepository {
    suspend fun pickDirectory(title: String, initialDirectory: String? = null): String?
    suspend fun pickFile(title: String, initialDirectory: String? = null, extensions: List<String>? = null): String?
}
