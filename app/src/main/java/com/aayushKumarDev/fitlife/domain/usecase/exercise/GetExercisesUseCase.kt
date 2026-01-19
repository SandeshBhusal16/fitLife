package com.aayushKumarDev.fitlife.domain.usecase.exercise

import com.aayushKumarDev.fitlife.data.model.Exercise
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.ExerciseRepository
import com.aayushKumarDev.fitlife.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/**
 * Use case for getting all exercises in a routine.
 */
class GetExercisesUseCase @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) {
    operator fun invoke(routineId: String): Flow<Result<List<Exercise>>> {
        if (routineId.isBlank()) {
            return flowOf(Result.Error(Exception(Constants.ERROR_ROUTINE_NOT_FOUND)))
        }
        return exerciseRepository.getExercises(routineId)
    }
}
