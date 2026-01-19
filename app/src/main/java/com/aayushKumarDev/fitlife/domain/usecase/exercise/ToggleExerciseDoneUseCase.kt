package com.aayushKumarDev.fitlife.domain.usecase.exercise

import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.ExerciseRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for toggling an exercise's done status.
 */
class ToggleExerciseDoneUseCase @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) {
    suspend operator fun invoke(
        routineId: String,
        exerciseId: String,
        isDone: Boolean
    ): Result<Unit> {
        if (routineId.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_ROUTINE_NOT_FOUND))
        }
        if (exerciseId.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EXERCISE_NOT_FOUND))
        }
        return exerciseRepository.toggleExerciseDone(routineId, exerciseId, isDone)
    }
}
