package com.interview.baseapp.util

/**
 * Unified exception types for the entire app.
 * Maps network/db errors into a single sealed hierarchy
 * so the UI layer only deals with these known types.
 */
sealed class AppException(
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause) {

    /** No internet connection detected */
    class NoInternet(cause: Throwable? = null) :
        AppException("No internet connection", cause)

    /** Server returned an error response (4xx, 5xx) */
    class ServerError(val code: Int, msg: String, cause: Throwable? = null) :
        AppException("Server error ($code): $msg", cause)

    /** Request timed out */
    class Timeout(cause: Throwable? = null) :
        AppException("Request timed out", cause)

    /** JSON parsing / serialization failed */
    class ParseError(cause: Throwable? = null) :
        AppException("Failed to parse response", cause)

    /** Local database error */
    class DatabaseError(cause: Throwable? = null) :
        AppException("Database error", cause)

    /** Catch-all for unexpected errors */
    class Unknown(cause: Throwable? = null) :
        AppException(cause?.message ?: "An unknown error occurred", cause)
}
