package com.sentuh.dsv2.data.utils

/**
 * @author riezky maisyar
 */

sealed class Resource<T, U>(
    val data: T? = null,
    val message: String? = null,
    val statusCode: ErrorType = ErrorType.UNKNOWN_EXCEPTION,
    val errorResponse: U? = null
) {
    class Success<T, U>(data: T) : Resource<T, U>(data)
    class Error<T, U>(
        statusCode: ErrorType,
        message: String,
        data: T? = null,
        errorResponse: U? = null
    ) : Resource<T, U>(data, message, statusCode, errorResponse)
    class Loading<T, U>(data: T? = null) : Resource<T, U>(data)

    suspend fun onLoading(block: (T?) -> Unit) : Resource<T, U> {
        if (this is Loading) block(data)
        return this
    }

    suspend fun onSuccess(block: suspend (T?) -> Unit) : Resource<T, U> {
        if (this is Success) block(data)
        return this
    }

    suspend fun onFailure(block: suspend (ErrorType, String?, T?) -> Unit) : Resource<T, U> {
        if (this is Error) block(statusCode, message, data)
        return this
    }
}

enum class ErrorType {
    CLIENT_EXCEPTION,
    HTTP_EXCEPTION,
    SERVER_EXCEPTION,
    UNKNOWN_EXCEPTION,
    IO_EXCEPTION,
    TIMEOUT_EXCEPTION,
    SERIALIZATION_EXCEPTION
}