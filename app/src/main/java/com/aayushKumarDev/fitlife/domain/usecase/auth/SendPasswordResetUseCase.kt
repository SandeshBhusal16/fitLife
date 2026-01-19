package com.aayushKumarDev.fitlife.domain.usecase.auth

import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for sending a password reset email.
 */
class SendPasswordResetUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Result<Unit> {
        if (email.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_EMAIL))
        }
        if (!isValidEmail(email)) {
            return Result.Error(Exception(Constants.ERROR_INVALID_EMAIL))
        }

        return authRepository.sendPasswordResetEmail(email.trim())
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
