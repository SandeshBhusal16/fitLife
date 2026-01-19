package com.aayushKumarDev.fitlife.domain.usecase.auth

import com.aayushKumarDev.fitlife.data.model.User
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for signing in a user with email and password.
 */
class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        // Validate inputs
        if (email.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_EMAIL))
        }
        if (password.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_PASSWORD))
        }
        if (!isValidEmail(email)) {
            return Result.Error(Exception(Constants.ERROR_INVALID_EMAIL))
        }

        return authRepository.signInWithEmail(email.trim(), password)
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
