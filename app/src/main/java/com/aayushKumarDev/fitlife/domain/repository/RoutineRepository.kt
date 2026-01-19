package com.aayushKumarDev.fitlife.domain.repository

import com.aayushKumarDev.fitlife.data.model.Routine
import com.aayushKumarDev.fitlife.domain.model.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for routine operations.
 * Defines the contract for all routine-related data operations.
 */
interface RoutineRepository {

    /**
     * Get all routines for the current user as a Flow.
     * Emits updates whenever the routines change.
     *
     * @param userId The user ID to fetch routines for
     * @return Flow of Result containing list of routines
     */
    fun getRoutines(userId: String): Flow<Result<List<Routine>>>

    /**
     * Get a single routine by ID.
     *
     * @param routineId The routine ID to fetch
     * @return Result containing the Routine or an error
     */
    suspend fun getRoutineById(routineId: String): Result<Routine>

    /**
     * Create a new routine.
     *
     * @param routine The routine to create
     * @return Result containing the created routine ID or an error
     */
    suspend fun createRoutine(routine: Routine): Result<String>

    /**
     * Update an existing routine.
     *
     * @param routine The routine with updated data
     * @return Result indicating success or failure
     */
    suspend fun updateRoutine(routine: Routine): Result<Unit>

    /**
     * Delete a routine and all its exercises.
     *
     * @param routineId The routine ID to delete
     * @return Result indicating success or failure
     */
    suspend fun deleteRoutine(routineId: String): Result<Unit>

    /**
     * Search routines by name.
     *
     * @param userId The user ID to search routines for
     * @param query The search query
     * @return Flow of Result containing matching routines
     */
    fun searchRoutines(userId: String, query: String): Flow<Result<List<Routine>>>
}
