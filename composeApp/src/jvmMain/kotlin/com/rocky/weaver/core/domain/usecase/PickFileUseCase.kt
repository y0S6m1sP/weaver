package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.repository.SystemRepository

class PickFileUseCase(private val systemRepository: SystemRepository) {
    suspend operator fun invoke(title: String, initialDirectory: String? = null, extensions: List<String>? = null): String? {
        return systemRepository.pickFile(title, initialDirectory, extensions)
    }
}
