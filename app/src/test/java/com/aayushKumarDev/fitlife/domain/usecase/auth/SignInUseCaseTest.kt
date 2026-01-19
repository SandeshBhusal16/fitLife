package com.aayushKumarDev.fitlife.domain.usecase.auth

import com.aayushKumarDev.fitlife.data.model.User
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.util.Constants
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for SignInUseCase.
 */
class SignInUseCaseTest {

    private lateinit var authRepository: AuthRepository
    private lateinit var signInUseCase: SignInUseCase

    @Before
    fun setUp() {
        authRepository = mockk()
        signInUseCase = SignInUseCase(authRepository)
    }

    @Test
    fun `signIn with valid credentials returns success`() = runTest {
        // Given
        val email = "test@example.com"
        val password = "password123"
        val expectedUser = User(
            uid = "123",
            email = email,
            displayName = "Test User"
        )
        coEvery { authRepository.signInWithEmail(email, password) } returns Result.Success(expectedUser)

        // When
        val result = signInUseCase(email, password)

        // Then
        assertTrue(result is Result.Success)
        assertEquals(expectedUser, (result as Result.Success).data)
    }

    @Test
    fun `signIn with empty email returns error`() = runTest {
        // Given
        val email = ""
        val password = "password123"

        // When
        val result = signInUseCase(email, password)

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_EMPTY_EMAIL, (result as Result.Error).exception.message)
    }

    @Test
    fun `signIn with blank email returns error`() = runTest {
        // Given
        val email = "   "
        val password = "password123"

        // When
        val result = signInUseCase(email, password)

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_EMPTY_EMAIL, (result as Result.Error).exception.message)
    }

    @Test
    fun `signIn with empty password returns error`() = runTest {
        // Given
        val email = "test@example.com"
        val password = ""

        // When
        val result = signInUseCase(email, password)

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_EMPTY_PASSWORD, (result as Result.Error).exception.message)
    }

    @Test
    fun `signIn with invalid email format returns error`() = runTest {
        // Given
        val email = "invalid-email"
        val password = "password123"

        // When
        val result = signInUseCase(email, password)

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_INVALID_EMAIL, (result as Result.Error).exception.message)
    }

    @Test
    fun `signIn trims email before sending`() = runTest {
        // Given
        val email = "  test@example.com  "
        val password = "password123"
        val expectedUser = User(uid = "123", email = "test@example.com", displayName = "Test")
        coEvery { authRepository.signInWithEmail("test@example.com", password) } returns Result.Success(expectedUser)

        // When
        val result = signInUseCase(email, password)

        // Then
        assertTrue(result is Result.Success)
    }

    @Test
    fun `signIn propagates repository error`() = runTest {
        // Given
        val email = "test@example.com"
        val password = "password123"
        val errorMessage = "Network error"
        coEvery { authRepository.signInWithEmail(email, password) } returns Result.Error(Exception(errorMessage))

        // When
        val result = signInUseCase(email, password)

        // Then
        assertTrue(result is Result.Error)
        assertEquals(errorMessage, (result as Result.Error).exception.message)
    }
}
