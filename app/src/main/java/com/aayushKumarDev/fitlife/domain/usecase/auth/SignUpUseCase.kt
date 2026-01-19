package com.aayushKumarDev.fitlife.domain.usecase.auth

import com.aayushKumarDev.fitlife.data.model.User
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for creating a new user account.
 */
class SignUpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        confirmPassword: String,
        displayName: String
    ): Result<User> {
        // Validate inputs
        if (email.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_EMAIL))
        }
        if (password.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_PASSWORD))
        }
        if (displayName.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_NAME))
        }
        if (!isValidEmail(email)) {
            return Result.Error(Exception(Constants.ERROR_INVALID_EMAIL))
        }
        if (password.length < Constants.MIN_PASSWORD_LENGTH) {
            return Result.Error(Exception(Constants.ERROR_WEAK_PASSWORD))
        }
        if (password != confirmPassword) {
            return Result.Error(Exception(Constants.ERROR_PASSWORD_MISMATCH))
        }
        if (displayName.length > Constants.MAX_DISPLAY_NAME_LENGTH) {
            return Result.Error(Exception("Display name is too long"))
        }

        return authRepository.signUpWithEmail(
            email = email.trim(),
            password = password,
            displayName = displayName.trim()
        )
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
