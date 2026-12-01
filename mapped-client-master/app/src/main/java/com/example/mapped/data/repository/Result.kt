package com.example.mapped.data.repository

sealed class ApiResult<out T> {
    object Loading : ApiResult<Nothing>()
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()

    fun <R> map(transform: (T) -> R): ApiResult<R> {
        return when (this) {
            is Loading -> Loading
            is Success -> Success(transform(data))
            is Error -> Error(message)
        }
    }

    fun onSuccess(block: (T) -> Unit): ApiResult<T> {
        if (this is Success) block(data)
        return this
    }

    fun onError(block: (String) -> Unit): ApiResult<T> {
        if (this is Error) block(message)
        return this
    }
}