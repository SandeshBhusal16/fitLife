package com.aayushKumarDev.fitlife.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.aayushKumarDev.fitlife.data.model.User
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AuthRepository using Firebase Authentication.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override val currentUser: Flow<User?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            val firebaseUser = auth.currentUser
            val user = firebaseUser?.let {
                User(
                    uid = it.uid,
                    email = it.email ?: "",
                    displayName = it.displayName ?: "",
                    createdAt = it.metadata?.creationTimestamp ?: System.currentTimeMillis()
                )
            }
            trySend(user)
        }
        firebaseAuth.addAuthStateListener(authStateListener)
        awaitClose {
            firebaseAuth.removeAuthStateListener(authStateListener)
        }
    }

    override val isUserSignedIn: Boolean
        get() = firebaseAuth.currentUser != null

    override suspend fun signInWithEmail(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
                ?: return Result.Error(Exception(Constants.ERROR_AUTH_FAILED))

            val user = User(
                uid = firebaseUser.uid,
                email = firebaseUser.email ?: "",
                displayName = firebaseUser.displayName ?: "",
                createdAt = firebaseUser.metadata?.creationTimestamp ?: System.currentTimeMillis()
            )
            Result.Success(user)
        } catch (e: FirebaseAuthException) {
            Result.Error(Exception(mapFirebaseAuthError(e.errorCode)))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String
    ): Result<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
                ?: return Result.Error(Exception(Constants.ERROR_AUTH_FAILED))

            // Update display name
            val profileUpdates = userProfileChangeRequest {
                this.displayName = displayName
            }
            firebaseUser.updateProfile(profileUpdates).await()

            val user = User(
                uid = firebaseUser.uid,
                email = firebaseUser.email ?: "",
                displayName = displayName,
                createdAt = System.currentTimeMillis()
            )

            // Save user to Firestore
            saveUserToFirestore(user)

            Result.Success(user)
        } catch (e: FirebaseAuthException) {
            Result.Error(Exception(mapFirebaseAuthError(e.errorCode)))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            firebaseAuth.signOut()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.Success(Unit)
        } catch (e: FirebaseAuthException) {
            Result.Error(Exception(mapFirebaseAuthError(e.errorCode)))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun getCurrentUserId(): String? {
        return firebaseAuth.currentUser?.uid
    }

    private suspend fun saveUserToFirestore(user: User) {
        firestore.collection(Constants.COLLECTION_USERS)
            .document(user.uid)
            .set(user)
            .await()
    }

    private fun mapFirebaseAuthError(errorCode: String): String {
        return when (errorCode) {
            "ERROR_INVALID_EMAIL" -> Constants.ERROR_INVALID_EMAIL
            "ERROR_WRONG_PASSWORD" -> Constants.ERROR_WRONG_PASSWORD
            "ERROR_USER_NOT_FOUND" -> Constants.ERROR_USER_NOT_FOUND
            "ERROR_EMAIL_ALREADY_IN_USE" -> Constants.ERROR_EMAIL_IN_USE
            "ERROR_WEAK_PASSWORD" -> Constants.ERROR_WEAK_PASSWORD
            "ERROR_USER_DISABLED" -> "This account has been disabled"
            "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please try again later"
            "ERROR_OPERATION_NOT_ALLOWED" -> "This operation is not allowed"
            else -> Constants.ERROR_AUTH_FAILED
        }
    }
}
