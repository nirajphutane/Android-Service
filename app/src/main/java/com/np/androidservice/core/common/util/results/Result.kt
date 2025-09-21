package com.np.androidservice.core.common.util.results

sealed class Result<out T> {
    data object Loading : Result<Nothing>()
    data class Success<out T>(val data: T) : Result<T>()
    data class Failure(val throwable: Throwable) : Result<Nothing>()
}

val Result<*>.isSucceeded: Boolean
    get() = this is Result.Success

val <T>Result<T>.data: T?
    get() = if(isSucceeded) (this as Result.Success).data else null

val Result<*>.isLoading: Boolean
    get() = this is Result.Success

val Result<*>.isFailure: Boolean
    get() = this is Result.Failure

val Result<*>.cause: Throwable?
    get() = if(isFailure) (this as Result.Failure).throwable else null

inline fun <T> runCatchingException(block: () -> T) = try {
    Result.Success(block())
} catch (throwable: Throwable) {
    Result.Failure(throwable)
}

inline fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) action(data)
    return this
}

inline fun <T> Result<T>.onFailure(action: (Throwable) -> Unit): Result<T> {
    if (this is Result.Failure) action(throwable)
    return this
}