package com.aayushKumarDev.fitlife.domain.usecase.exercise

import com.aayushKumarDev.fitlife.data.model.Exercise
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.ExerciseRepository
import com.aayushKumarDev.fitlife.util.Constants
import javax.inject.Inject

/**
 * Use case for creating a new exercise.
 */
class CreateExerciseUseCase @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) {
    suspend operator fun invoke(
        routineId: String,
        name: String,
        instructions: String,
        equipment: List<String>,
        imageUrl: String? = null
    ): Result<String> {
        // Validate inputs
        if (routineId.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_ROUTINE_NOT_FOUND))
        }
        if (name.isBlank()) {
            return Result.Error(Exception(Constants.ERROR_EMPTY_EXERCISE_NAME))
        }
        if (name.length > Constants.MAX_EXERCISE_NAME_LENGTH) {
            return Result.Error(Exception("Exercise name is too long"))
        }
        if (instructions.length > Constants.MAX_EXERCISE_INSTRUCTIONS_LENGTH) {
            return Result.Error(Exception("Instructions are too long"))
        }

        val exercise = Exercise(
            routineId = routineId,
            name = name.trim(),
            instructions = instructions.trim(),
            equipment = equipment.map { it.trim() }.filter { it.isNotBlank() },
            imageUrl = imageUrl,
            done = false,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        return exerciseRepository.createExercise(routineId, exercise)
    }
}
