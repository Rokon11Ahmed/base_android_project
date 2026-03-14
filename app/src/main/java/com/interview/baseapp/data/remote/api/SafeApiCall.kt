package com.interview.baseapp.data.remote.api

import com.interview.baseapp.util.AppException
import com.interview.baseapp.util.Resource
import com.interview.baseapp.util.toAppException
import timber.log.Timber

/**
 * Wraps any suspend API call in a try-catch and returns Resource.
 * This is the SINGLE place where all API errors are caught and mapped.
 *
 * Usage:
 *   val result = safeApiCall { apiService.getItems() }
 */
suspend fun <T> safeApiCall(apiCall: suspend () -> T): Resource<T> {
    return try {
        Resource.Success(apiCall())
    } catch (e: Exception) {
        Timber.e(e, "API call failed")
        Resource.Error(e.toAppException())
    }
}
