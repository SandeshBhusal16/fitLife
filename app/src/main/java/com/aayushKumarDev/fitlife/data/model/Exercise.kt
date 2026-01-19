package com.aayushKumarDev.fitlife.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Data model representing an exercise within a workout routine.
 *
 * This model is used for storing exercise information in Firestore as a subcollection.
 * Firestore path: /routines/{routineId}/exercises/{exerciseId}
 *
 * The @DocumentId annotation automatically maps the Firestore document ID
 * to the id field when retrieving documents.
 *
 * @property id Firestore document ID (auto-generated)
 * @property routineId ID of the parent routine this exercise belongs to
 * @property name Name of the exercise (e.g., "Push-ups", "Squats")
 * @property instructions Detailed instructions on how to perform the exercise
 * @property equipment List of equipment needed for this exercise (e.g., ["Dumbbell", "Mat"])
 * @property imageUrl Optional URL to an image demonstrating the exercise
 * @property done Whether this exercise has been completed (for tracking progress)
 * @property createdAt Timestamp when the exercise was created (milliseconds since epoch)
 * @property updatedAt Timestamp when the exercise was last updated (milliseconds since epoch)
 */
data class Exercise(
    @DocumentId
    val id: String = "",
    val routineId: String = "",
    val name: String = "",
    val instructions: String = "",
    val equipment: List<String> = emptyList(),
    val imageUrl: String? = null,
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
