package com.rocky.weaver.core.domain.usecase

import com.rocky.weaver.core.domain.repository.SystemRepository

class PickDirectoryUseCase(private val systemRepository: SystemRepository) {
    suspend operator fun invoke(title: String, initialDirectory: String? = null): String? {
        return systemRepository.pickDirectory(title, initialDirectory)
    }
}
