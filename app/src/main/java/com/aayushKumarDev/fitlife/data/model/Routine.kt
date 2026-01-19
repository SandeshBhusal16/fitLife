package com.aayushKumarDev.fitlife.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Data model representing a workout routine.
 *
 * This model is used for storing routine information in Firestore.
 * Firestore path: /routines/{routineId}
 *
 * The @DocumentId annotation automatically maps the Firestore document ID
 * to the id field when retrieving documents.
 *
 * @property id Firestore document ID (auto-generated)
 * @property name Name of the workout routine
 * @property description Optional description of the routine
 * @property createdBy User ID of the user who created this routine
 * @property createdAt Timestamp when the routine was created (milliseconds since epoch)
 * @property updatedAt Timestamp when the routine was last updated (milliseconds since epoch)
 */
data class Routine(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val createdBy: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
