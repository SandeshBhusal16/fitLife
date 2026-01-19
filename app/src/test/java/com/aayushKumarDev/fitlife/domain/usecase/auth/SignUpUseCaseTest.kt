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
 * Unit tests for SignUpUseCase.
 */
class SignUpUseCaseTest {

    private lateinit var authRepository: AuthRepository
    private lateinit var signUpUseCase: SignUpUseCase

    @Before
    fun setUp() {
        authRepository = mockk()
        signUpUseCase = SignUpUseCase(authRepository)
    }

    @Test
    fun `signUp with valid data returns success`() = runTest {
        // Given
        val email = "test@example.com"
        val password = "password123"
        val confirmPassword = "password123"
        val displayName = "Test User"
        val expectedUser = User(uid = "123", email = email, displayName = displayName)
        coEvery { authRepository.signUpWithEmail(email, password, displayName) } returns Result.Success(expectedUser)

        // When
        val result = signUpUseCase(email, password, confirmPassword, displayName)

        // Then
        assertTrue(result is Result.Success)
        assertEquals(expectedUser, (result as Result.Success).data)
    }

    @Test
    fun `signUp with empty email returns error`() = runTest {
        // When
        val result = signUpUseCase("", "password123", "password123", "Test User")

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_EMPTY_EMAIL, (result as Result.Error).exception.message)
    }

    @Test
    fun `signUp with empty password returns error`() = runTest {
        // When
        val result = signUpUseCase("test@example.com", "", "", "Test User")

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_EMPTY_PASSWORD, (result as Result.Error).exception.message)
    }

    @Test
    fun `signUp with empty display name returns error`() = runTest {
        // When
        val result = signUpUseCase("test@example.com", "password123", "password123", "")

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_EMPTY_NAME, (result as Result.Error).exception.message)
    }

    @Test
    fun `signUp with invalid email returns error`() = runTest {
        // When
        val result = signUpUseCase("invalid-email", "password123", "password123", "Test User")

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_INVALID_EMAIL, (result as Result.Error).exception.message)
    }

    @Test
    fun `signUp with short password returns error`() = runTest {
        // When
        val result = signUpUseCase("test@example.com", "12345", "12345", "Test User")

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_WEAK_PASSWORD, (result as Result.Error).exception.message)
    }

    @Test
    fun `signUp with mismatched passwords returns error`() = runTest {
        // When
        val result = signUpUseCase("test@example.com", "password123", "different123", "Test User")

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_PASSWORD_MISMATCH, (result as Result.Error).exception.message)
    }

    @Test
    fun `signUp trims inputs before sending`() = runTest {
        // Given
        val email = "  test@example.com  "
        val displayName = "  Test User  "
        val expectedUser = User(uid = "123", email = "test@example.com", displayName = "Test User")
        coEvery { authRepository.signUpWithEmail("test@example.com", "password123", "Test User") } returns Result.Success(expectedUser)

        // When
        val result = signUpUseCase(email, "password123", "password123", displayName)

        // Then
        assertTrue(result is Result.Success)
    }
}
