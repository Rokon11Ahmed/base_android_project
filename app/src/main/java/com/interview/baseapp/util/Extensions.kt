package com.interview.baseapp.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import timber.log.Timber

/**
 * Wraps a Flow<T> into Flow<Resource<T>> with loading/error states.
 */
fun <T> Flow<T>.asResource(): Flow<Resource<T>> =
    map<T, Resource<T>> { Resource.Success(it) }
        .onStart { emit(Resource.Loading) }
        .catch { e ->
            Timber.e(e, "Flow error")
            emit(Resource.Error(e.toAppException()))
        }

/**
 * Maps any throwable to a typed AppException.
 */
fun Throwable.toAppException(): AppException = when (this) {
    is AppException -> this
    is java.net.UnknownHostException -> AppException.NoInternet(this)
    is java.net.SocketTimeoutException -> AppException.Timeout(this)
    is kotlinx.serialization.SerializationException -> AppException.ParseError(this)
    is io.ktor.client.plugins.ClientRequestException -> {
        AppException.ServerError(response.status.value, message ?: "Client error", this)
    }
    is io.ktor.client.plugins.ServerResponseException -> {
        AppException.ServerError(response.status.value, message ?: "Server error", this)
    }
    else -> AppException.Unknown(this)
}
