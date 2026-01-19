package com.aayushKumarDev.fitlife.domain.usecase.routine

import com.aayushKumarDev.fitlife.data.model.Routine
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.domain.repository.RoutineRepository
import com.aayushKumarDev.fitlife.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/**
 * Use case for getting all routines for the current user.
 */
class GetRoutinesUseCase @Inject constructor(
    private val routineRepository: RoutineRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<Result<List<Routine>>> {
        val userId = authRepository.getCurrentUserId()
            ?: return flowOf(Result.Error(Exception(Constants.ERROR_NOT_AUTHENTICATED)))

        return routineRepository.getRoutines(userId)
    }
}
