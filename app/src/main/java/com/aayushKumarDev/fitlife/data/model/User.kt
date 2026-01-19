package com.aayushKumarDev.fitlife.data.model

/**
 * Data model representing a user in the FitLife application.
 *
 * This model is used for storing user profile information in Firestore.
 * Firestore path: /users/{uid}
 *
 * @property uid Unique user identifier from Firebase Authentication
 * @property email User's email address
 * @property displayName User's display name
 * @property createdAt Timestamp when the user account was created (milliseconds since epoch)
 */
data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
