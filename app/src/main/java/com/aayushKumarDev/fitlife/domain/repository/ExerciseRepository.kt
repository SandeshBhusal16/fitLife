package com.aayushKumarDev.fitlife.domain.repository

import com.aayushKumarDev.fitlife.data.model.Exercise
import com.aayushKumarDev.fitlife.domain.model.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for exercise operations.
 * Defines the contract for all exercise-related data operations.
 */
interface ExerciseRepository {

    /**
     * Get all exercises for a specific routine as a Flow.
     * Emits updates whenever the exercises change.
     *
     * @param routineId The routine ID to fetch exercises for
     * @return Flow of Result containing list of exercises
     */
    fun getExercises(routineId: String): Flow<Result<List<Exercise>>>

    /**
     * Get a single exercise by ID.
     *
     * @param routineId The parent routine ID
     * @param exerciseId The exercise ID to fetch
     * @return Result containing the Exercise or an error
     */
    suspend fun getExerciseById(routineId: String, exerciseId: String): Result<Exercise>

    /**
     * Create a new exercise in a routine.
     *
     * @param routineId The parent routine ID
     * @param exercise The exercise to create
     * @return Result containing the created exercise ID or an error
     */
    suspend fun createExercise(routineId: String, exercise: Exercise): Result<String>

    /**
     * Update an existing exercise.
     *
     * @param routineId The parent routine ID
     * @param exercise The exercise with updated data
     * @return Result indicating success or failure
     */
    suspend fun updateExercise(routineId: String, exercise: Exercise): Result<Unit>

    /**
     * Delete an exercise.
     *
     * @param routineId The parent routine ID
     * @param exerciseId The exercise ID to delete
     * @return Result indicating success or failure
     */
    suspend fun deleteExercise(routineId: String, exerciseId: String): Result<Unit>

    /**
     * Toggle the done status of an exercise.
     *
     * @param routineId The parent routine ID
     * @param exerciseId The exercise ID to toggle
     * @param isDone The new done status
     * @return Result indicating success or failure
     */
    suspend fun toggleExerciseDone(routineId: String, exerciseId: String, isDone: Boolean): Result<Unit>

    /**
     * Get all exercises across all routines for a user (for checklist generation).
     *
     * @param userId The user ID
     * @return Flow of Result containing list of all exercises
     */
    fun getAllExercisesForUser(userId: String): Flow<Result<List<Exercise>>>

    /**
     * Reset all exercises in a routine to not done.
     *
     * @param routineId The routine ID
     * @return Result indicating success or failure
     */
    suspend fun resetAllExercises(routineId: String): Result<Unit>
}
