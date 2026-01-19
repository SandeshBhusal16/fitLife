package com.aayushKumarDev.fitlife.domain.usecase.routine

import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.RoutineRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for deleting a routine.
 */
class DeleteRoutineUseCase @Inject constructor(
    private val routineRepository: RoutineRepository
) {
    suspend operator fun invoke(routineId: String): Result<Unit> {
        if (routineId.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_ROUTINE_NOT_FOUND))
        }
        return routineRepository.deleteRoutine(routineId)
    }
}
