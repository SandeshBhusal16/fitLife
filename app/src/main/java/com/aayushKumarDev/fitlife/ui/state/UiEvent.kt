package com.aayushKumarDev.fitlife.ui.state

/**
 * A sealed class representing one-time UI events that should be consumed once.
 *
 * These events are used for actions like navigation, showing snackbars, or displaying toasts.
 * Unlike UiState, these events should only be handled once and not persist across recompositions.
 *
 * Use SharedFlow to emit these events from ViewModels and collect them in Composables.
 */
sealed class UiEvent {
    /**
     * Event to show a snackbar with a message.
     *
     * @param message The message to display in the snackbar
     * @param actionLabel Optional action button label (e.g., "UNDO")
     */
    data class ShowSnackbar(
        val message: String,
        val actionLabel: String? = null
    ) : UiEvent()

    /**
     * Event to show a toast message.
     *
     * @param message The message to display in the toast
     * @param isLong Whether to show a long toast (default: false)
     */
    data class ShowToast(
        val message: String,
        val isLong: Boolean = false
    ) : UiEvent()

    /**
     * Event to navigate to a specific route.
     *
     * @param route The navigation route to navigate to
     * @param popUpTo Optional route to pop up to (inclusive)
     */
    data class Navigate(
        val route: String,
        val popUpTo: String? = null
    ) : UiEvent()

    /**
     * Event to navigate back to the previous screen.
     */
    data object NavigateBack : UiEvent()

    /**
     * Event to navigate back with a result.
     *
     * @param key The key to associate with the result
     * @param value The result value to pass back
     */
    data class NavigateBackWithResult<T>(
        val key: String,
        val value: T
    ) : UiEvent()

    /**
     * Event to show a generic error dialog.
     *
     * @param title The dialog title
     * @param message The error message
     */
    data class ShowErrorDialog(
        val title: String,
        val message: String
    ) : UiEvent()

    /**
     * Event to show a confirmation dialog.
     *
     * @param title The dialog title
     * @param message The confirmation message
     * @param onConfirm Callback to execute on confirmation
     */
    data class ShowConfirmDialog(
        val title: String,
        val message: String,
        val onConfirm: () -> Unit
    ) : UiEvent()
}
