package com.aayushKumarDev.fitlife.domain.repository

import com.aayushKumarDev.fitlife.data.model.User
import com.aayushKumarDev.fitlife.domain.model.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for authentication operations.
 * Defines the contract for all auth-related data operations.
 */
interface AuthRepository {

    /**
     * Get the currently authenticated user as a Flow.
     * Emits null when no user is signed in.
     */
    val currentUser: Flow<User?>

    /**
     * Check if a user is currently signed in.
     */
    val isUserSignedIn: Boolean

    /**
     * Sign in with email and password.
     *
     * @param email User's email address
     * @param password User's password
     * @return Result containing the authenticated User or an error
     */
    suspend fun signInWithEmail(email: String, password: String): Result<User>

    /**
     * Create a new user account with email and password.
     *
     * @param email User's email address
     * @param password User's password
     * @param displayName User's display name
     * @return Result containing the created User or an error
     */
    suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String
    ): Result<User>

    /**
     * Sign out the current user.
     *
     * @return Result indicating success or failure
     */
    suspend fun signOut(): Result<Unit>

    /**
     * Send a password reset email.
     *
     * @param email User's email address
     * @return Result indicating success or failure
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>

    /**
     * Get the current user's UID, or null if not signed in.
     */
    fun getCurrentUserId(): String?
}
