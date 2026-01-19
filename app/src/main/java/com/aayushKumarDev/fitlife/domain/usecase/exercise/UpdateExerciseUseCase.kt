package com.aayushKumarDev.fitlife.domain.usecase.exercise

import com.aayushKumarDev.fitlife.data.model.Exercise
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.ExerciseRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for updating an existing exercise.
 */
class UpdateExerciseUseCase @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) {
    suspend operator fun invoke(routineId: String, exercise: Exercise): Result<Unit> {
        // Validate inputs
        if (routineId.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_ROUTINE_NOT_FOUND))
        }
        if (exercise.id.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EXERCISE_NOT_FOUND))
        }
        if (exercise.name.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_EXERCISE_NAME))
        }
        if (exercise.name.length > Constants.MAX_EXERCISE_NAME_LENGTH) {
            return Result.Error(Exception("Exercise name is too long"))
        }
        if (exercise.instructions.length > Constants.MAX_EXERCISE_INSTRUCTIONS_LENGTH) {
            return Result.Error(Exception("Instructions are too long"))
        }

        return exerciseRepository.updateExercise(routineId, exercise)
    }
}
