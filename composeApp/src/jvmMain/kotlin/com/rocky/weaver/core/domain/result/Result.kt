package com.rocky.weaver.core.domain.result

import com.rocky.weaver.core.domain.error.DomainError

sealed interface Result<out D, out E : DomainError> {
    data class Success<D>(val data: D) : Result<D, Nothing>
    data class Failure<E : DomainError>(val error: E) : Result<Nothing, E>
}

fun <D, E : DomainError> Result<D, E>.isSuccess(): Boolean = this is Result.Success
fun <D, E : DomainError> Result<D, E>.isFailure(): Boolean = this is Result.Failure

fun <D, E : DomainError> Result<D, E>.getOrNull(): D? = when (this) {
    is Result.Success -> data
    is Result.Failure -> null
}

inline fun <D, E : DomainError> Result<D, E>.onSuccess(action: (D) -> Unit): Result<D, E> {
    if (this is Result.Success) action(data)
    return this
}

inline fun <D, E : DomainError> Result<D, E>.onFailure(action: (E) -> Unit): Result<D, E> {
    if (this is Result.Failure) action(error)
    return this
}

inline fun <D, E : DomainError, R> Result<D, E>.map(transform: (D) -> R): Result<R, E> = when (this) {
    is Result.Success -> Result.Success(transform(data))
    is Result.Failure -> this
}

