package com.aayushKumarDev.fitlife.domain.usecase.routine

import com.aayushKumarDev.fitlife.data.model.Routine
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.domain.repository.RoutineRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for creating a new routine.
 */
class CreateRoutineUseCase @Inject constructor(
    private val routineRepository: RoutineRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(name: String, description: String): Result<String> {
        // Validate inputs
        if (name.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_ROUTINE_NAME))
        }
        if (name.length > Constants.MAX_ROUTINE_NAME_LENGTH) {
            return Result.Error(Exception("Routine name is too long"))
        }
        if (description.length > Constants.MAX_ROUTINE_DESCRIPTION_LENGTH) {
            return Result.Error(Exception("Description is too long"))
        }

        val userId = authRepository.getCurrentUserId()
            ?: return Result.Error(Exception(Constants.ERROR_NOT_AUTHENTICATED))

        val routine = Routine(
            name = name.trim(),
            description = description.trim(),
            createdBy = userId,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        return routineRepository.createRoutine(routine)
    }
}
