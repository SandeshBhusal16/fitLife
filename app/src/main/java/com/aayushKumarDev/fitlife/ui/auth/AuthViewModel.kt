package com.aayushKumarDev.fitlife.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aayushKumarDev.fitlife.data.model.User
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.usecase.auth.GetCurrentUserUseCase
import com.aayushKumarDev.fitlife.domain.usecase.auth.SendPasswordResetUseCase
import com.aayushKumarDev.fitlife.domain.usecase.auth.SignInUseCase
import com.aayushKumarDev.fitlife.domain.usecase.auth.SignOutUseCase
import com.aayushKumarDev.fitlife.domain.usecase.auth.SignUpUseCase
import com.aayushKumarDev.fitlife.ui.navigation.Route
import com.aayushKumarDev.fitlife.ui.state.UiEvent
import com.aayushKumarDev.fitlife.ui.state.UiState
import com.aayushKumarDev.fitlife.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for authentication screens (Login, Register).
 * Handles user authentication state and auth-related operations.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val sendPasswordResetUseCase: SendPasswordResetUseCase
) : ViewModel() {

    private val _authState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val authState: StateFlow<UiState<User>> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    // Form state
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    private val _displayName = MutableStateFlow("")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible: StateFlow<Boolean> = _isPasswordVisible.asStateFlow()

    init {
        observeCurrentUser()
    }

    private fun observeCurrentUser() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { user ->
                _currentUser.value = user
            }
        }
    }

    fun onEmailChange(email: String) {
        _email.value = email
    }

    fun onPasswordChange(password: String) {
        _password.value = password
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _confirmPassword.value = confirmPassword
    }

    fun onDisplayNameChange(displayName: String) {
        _displayName.value = displayName
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    fun signIn() {
        viewModelScope.launch {
            _authState.value = UiState.Loading

            when (val result = signInUseCase(_email.value, _password.value)) {
                is Result.Success -> {
                    _authState.value = UiState.Success(result.data)
                    clearForm()
                    _uiEvent.emit(
                        UiEvent.Navigate(
                            route = Route.RoutineList.route,
                            popUpTo = Route.Login.route
                        )
                    )
                }
                is Result.Error -> {
                    _authState.value = UiState.Error(
                        result.exception.message ?: Constants.ERROR_AUTH_FAILED
                    )
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: Constants.ERROR_AUTH_FAILED
                        )
                    )
                }
                is Result.Loading -> {
                    _authState.value = UiState.Loading
                }
            }
        }
    }

    fun signUp() {
        viewModelScope.launch {
            _authState.value = UiState.Loading

            when (val result = signUpUseCase(
                email = _email.value,
                password = _password.value,
                confirmPassword = _confirmPassword.value,
                displayName = _displayName.value
            )) {
                is Result.Success -> {
                    _authState.value = UiState.Success(result.data)
                    clearForm()
                    _uiEvent.emit(UiEvent.ShowSnackbar(Constants.SUCCESS_ACCOUNT_CREATED))
                    _uiEvent.emit(
                        UiEvent.Navigate(
                            route = Route.RoutineList.route,
                            popUpTo = Route.Register.route
                        )
                    )
                }
                is Result.Error -> {
                    _authState.value = UiState.Error(
                        result.exception.message ?: Constants.ERROR_AUTH_FAILED
                    )
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: Constants.ERROR_AUTH_FAILED
                        )
                    )
                }
                is Result.Loading -> {
                    _authState.value = UiState.Loading
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            when (val result = signOutUseCase()) {
                is Result.Success -> {
                    _authState.value = UiState.Idle
                    _uiEvent.emit(
                        UiEvent.Navigate(
                            route = Route.Login.route,
                            popUpTo = Route.RoutineList.route
                        )
                    )
                }
                is Result.Error -> {
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: "Failed to sign out"
                        )
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }

    fun sendPasswordReset() {
        viewModelScope.launch {
            when (val result = sendPasswordResetUseCase(_email.value)) {
                is Result.Success -> {
                    _uiEvent.emit(UiEvent.ShowSnackbar(Constants.SUCCESS_PASSWORD_RESET_SENT))
                }
                is Result.Error -> {
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: "Failed to send reset email"
                        )
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }

    private fun clearForm() {
        _email.value = ""
        _password.value = ""
        _confirmPassword.value = ""
        _displayName.value = ""
    }

    fun resetState() {
        _authState.value = UiState.Idle
    }
}
