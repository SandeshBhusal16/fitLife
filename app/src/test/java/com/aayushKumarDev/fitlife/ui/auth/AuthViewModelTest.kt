package com.aayushKumarDev.fitlife.ui.auth

import app.cash.turbine.test
import com.aayushKumarDev.fitlife.data.model.User
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.usecase.auth.GetCurrentUserUseCase
import com.aayushKumarDev.fitlife.domain.usecase.auth.SendPasswordResetUseCase
import com.aayushKumarDev.fitlife.domain.usecase.auth.SignInUseCase
import com.aayushKumarDev.fitlife.domain.usecase.auth.SignOutUseCase
import com.aayushKumarDev.fitlife.domain.usecase.auth.SignUpUseCase
import com.aayushKumarDev.fitlife.ui.state.UiEvent
import com.aayushKumarDev.fitlife.ui.state.UiState
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for AuthViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private lateinit var signInUseCase: SignInUseCase
    private lateinit var signUpUseCase: SignUpUseCase
    private lateinit var signOutUseCase: SignOutUseCase
    private lateinit var getCurrentUserUseCase: GetCurrentUserUseCase
    private lateinit var sendPasswordResetUseCase: SendPasswordResetUseCase
    private lateinit var viewModel: AuthViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        signInUseCase = mockk()
        signUpUseCase = mockk()
        signOutUseCase = mockk()
        getCurrentUserUseCase = mockk()
        sendPasswordResetUseCase = mockk()

        every { getCurrentUserUseCase() } returns flowOf(null)

        viewModel = AuthViewModel(
            signInUseCase,
            signUpUseCase,
            signOutUseCase,
            getCurrentUserUseCase,
            sendPasswordResetUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is idle`() = runTest {
        assertEquals(UiState.Idle, viewModel.authState.value)
    }

    @Test
    fun `onEmailChange updates email state`() = runTest {
        // When
        viewModel.onEmailChange("test@example.com")

        // Then
        assertEquals("test@example.com", viewModel.email.value)
    }

    @Test
    fun `onPasswordChange updates password state`() = runTest {
        // When
        viewModel.onPasswordChange("password123")

        // Then
        assertEquals("password123", viewModel.password.value)
    }

    @Test
    fun `onDisplayNameChange updates displayName state`() = runTest {
        // When
        viewModel.onDisplayNameChange("John Doe")

        // Then
        assertEquals("John Doe", viewModel.displayName.value)
    }

    @Test
    fun `togglePasswordVisibility toggles visibility`() = runTest {
        // Initially false
        assertEquals(false, viewModel.isPasswordVisible.value)

        // When
        viewModel.togglePasswordVisibility()

        // Then
        assertEquals(true, viewModel.isPasswordVisible.value)

        // When toggled again
        viewModel.togglePasswordVisibility()

        // Then
        assertEquals(false, viewModel.isPasswordVisible.value)
    }

    @Test
    fun `signIn success updates state and emits navigate event`() = runTest {
        // Given
        val user = User(uid = "123", email = "test@example.com", displayName = "Test")
        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("password123")
        coEvery { signInUseCase("test@example.com", "password123") } returns Result.Success(user)

        viewModel.uiEvent.test {
            // When
            viewModel.signIn()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            assertTrue(viewModel.authState.value is UiState.Success)
            val event = awaitItem()
            assertTrue(event is UiEvent.Navigate)
        }
    }

    @Test
    fun `signIn failure updates state and emits snackbar event`() = runTest {
        // Given
        val errorMessage = "Invalid credentials"
        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("wrongpassword")
        coEvery { signInUseCase("test@example.com", "wrongpassword") } returns Result.Error(Exception(errorMessage))

        viewModel.uiEvent.test {
            // When
            viewModel.signIn()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            assertTrue(viewModel.authState.value is UiState.Error)
            assertEquals(errorMessage, (viewModel.authState.value as UiState.Error).message)
            val event = awaitItem()
            assertTrue(event is UiEvent.ShowSnackbar)
            assertEquals(errorMessage, (event as UiEvent.ShowSnackbar).message)
        }
    }

    @Test
    fun `signUp success clears form and emits events`() = runTest {
        // Given
        val user = User(uid = "123", email = "test@example.com", displayName = "Test User")
        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("password123")
        viewModel.onConfirmPasswordChange("password123")
        viewModel.onDisplayNameChange("Test User")
        coEvery { signUpUseCase("test@example.com", "password123", "password123", "Test User") } returns Result.Success(user)

        viewModel.uiEvent.test {
            // When
            viewModel.signUp()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            assertTrue(viewModel.authState.value is UiState.Success)
            // Form should be cleared
            assertEquals("", viewModel.email.value)
            assertEquals("", viewModel.password.value)
            // Should emit snackbar then navigate
            val snackbarEvent = awaitItem()
            assertTrue(snackbarEvent is UiEvent.ShowSnackbar)
            val navigateEvent = awaitItem()
            assertTrue(navigateEvent is UiEvent.Navigate)
        }
    }

    @Test
    fun `resetState sets state to idle`() = runTest {
        // Given - set some state
        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("password")
        coEvery { signInUseCase(any(), any()) } returns Result.Error(Exception("Error"))
        viewModel.signIn()
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.resetState()

        // Then
        assertEquals(UiState.Idle, viewModel.authState.value)
    }
}
