package com.aayushKumarDev.fitlife.domain.usecase.routine

import com.aayushKumarDev.fitlife.data.model.Routine
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.RoutineRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for getting a single routine by ID.
 */
class GetRoutineByIdUseCase @Inject constructor(
    private val routineRepository: RoutineRepository
) {
    suspend operator fun invoke(routineId: String): Result<Routine> {
        if (routineId.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_ROUTINE_NOT_FOUND))
        }
        return routineRepository.getRoutineById(routineId)
    }
}
