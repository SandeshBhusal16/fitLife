package com.aayushKumarDev.fitlife.ui.state

/**
 * A sealed class representing the UI state of a screen or component.
 *
 * This class provides a consistent way to manage different states in the UI layer,
 * making it easy to show loading indicators, display data, or show error messages.
 *
 * @param T The type of data displayed when in Success state
 */
sealed class UiState<out T> {
    /**
     * Initial state before any operation has started.
     */
    data object Idle : UiState<Nothing>()

    /**
     * State indicating an ongoing operation (e.g., fetching data).
     */
    data object Loading : UiState<Nothing>()

    /**
     * State indicating a successful operation with data to display.
     *
     * @param data The data to be displayed in the UI
     */
    data class Success<T>(val data: T) : UiState<T>()

    /**
     * State indicating an error occurred.
     *
     * @param message The error message to display to the user
     */
    data class Error(val message: String) : UiState<Nothing>()
}

/**
 * Extension function to check if the UI state is idle.
 */
fun <T> UiState<T>.isIdle(): Boolean = this is UiState.Idle

/**
 * Extension function to check if the UI state is loading.
 */
fun <T> UiState<T>.isLoading(): Boolean = this is UiState.Loading

/**
 * Extension function to check if the UI state is successful.
 */
fun <T> UiState<T>.isSuccess(): Boolean = this is UiState.Success

/**
 * Extension function to check if the UI state is an error.
 */
fun <T> UiState<T>.isError(): Boolean = this is UiState.Error

/**
 * Extension function to get data or null.
 */
fun <T> UiState<T>.dataOrNull(): T? = when (this) {
    is UiState.Success -> data
    else -> null
}

/**
 * Extension function to get error message or null.
 */
fun <T> UiState<T>.errorMessageOrNull(): String? = when (this) {
    is UiState.Error -> message
    else -> null
}
