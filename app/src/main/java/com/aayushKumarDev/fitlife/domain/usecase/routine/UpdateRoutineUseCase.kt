package com.aayushKumarDev.fitlife.domain.usecase.routine

import com.aayushKumarDev.fitlife.data.model.Routine
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.RoutineRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for updating an existing routine.
 */
class UpdateRoutineUseCase @Inject constructor(
    private val routineRepository: RoutineRepository
) {
    suspend operator fun invoke(routine: Routine): Result<Unit> {
        // Validate inputs
        if (routine.id.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_ROUTINE_NOT_FOUND))
        }
        if (routine.name.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_ROUTINE_NAME))
        }
        if (routine.name.length > Constants.MAX_ROUTINE_NAME_LENGTH) {
            return Result.Error(Exception("Routine name is too long"))
        }
        if (routine.description.length > Constants.MAX_ROUTINE_DESCRIPTION_LENGTH) {
            return Result.Error(Exception("Description is too long"))
        }

        return routineRepository.updateRoutine(routine)
    }
}
