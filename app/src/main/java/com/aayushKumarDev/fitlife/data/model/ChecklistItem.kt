package com.aayushKumarDev.fitlife.data.model

/**
 * Data model representing an aggregated equipment checklist item.
 *
 * This model is NOT stored in Firestore. It is computed on-the-fly
 * by aggregating equipment from selected routines' exercises.
 *
 * Used in the checklist feature to show users what equipment they need
 * across multiple workout routines.
 *
 * @property equipment Name of the equipment (e.g., "Dumbbell", "Resistance Band")
 * @property count Number of routines that require this equipment
 * @property routines List of routine names that use this equipment
 */
data class ChecklistItem(
    val equipment: String,
    val count: Int,
    val routines: List<String>
)
