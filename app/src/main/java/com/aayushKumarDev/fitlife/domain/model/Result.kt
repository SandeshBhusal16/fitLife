package com.aayushKumarDev.fitlife.domain.model

/**
 * A sealed class representing the result of an asynchronous operation.
 *
 * This class provides a type-safe way to handle success, error, and loading states
 * for operations like network requests, database queries, and Firebase calls.
 *
 * @param T The type of data returned on success
 */
sealed class Result<out T> {
    /**
     * Represents a successful operation with data.
     *
     * @param data The result data
     */
    data class Success<T>(val data: T) : Result<T>()

    /**
     * Represents a failed operation with an exception.
     *
     * @param exception The error that occurred
     */
    data class Error(val exception: Exception) : Result<Nothing>()

    /**
     * Represents an ongoing operation.
     */
    data object Loading : Result<Nothing>()
}

/**
 * Extension function to check if the result is successful.
 */
fun <T> Result<T>.isSuccess(): Boolean = this is Result.Success

/**
 * Extension function to check if the result is an error.
 */
fun <T> Result<T>.isError(): Boolean = this is Result.Error

/**
 * Extension function to check if the result is loading.
 */
fun <T> Result<T>.isLoading(): Boolean = this is Result.Loading

/**
 * Extension function to get data or null.
 */
fun <T> Result<T>.dataOrNull(): T? = when (this) {
    is Result.Success -> data
    else -> null
}

/**
 * Extension function to get error or null.
 */
fun <T> Result<T>.errorOrNull(): Exception? = when (this) {
    is Result.Error -> exception
    else -> null
}
