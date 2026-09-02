package com.rocky.weaver.core.domain.error

sealed interface DomainError {
    val message: String
    val technicalDetails: String? get() = null
}
