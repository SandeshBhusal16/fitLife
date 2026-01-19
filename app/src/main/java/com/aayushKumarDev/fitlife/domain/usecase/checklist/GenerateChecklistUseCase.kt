package com.aayushKumarDev.fitlife.domain.usecase.checklist

import com.aayushKumarDev.fitlife.data.model.ChecklistItem
import com.aayushKumarDev.fitlife.data.model.Exercise
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.domain.repository.ExerciseRepository
import com.aayushKumarDev.fitlife.domain.repository.RoutineRepository
import com.aayushKumarDev.fitlife.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Use case for generating equipment checklist from all user's exercises.
 * Aggregates equipment across all routines and counts occurrences.
 */
class GenerateChecklistUseCase @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val routineRepository: RoutineRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<Result<List<ChecklistItem>>> {
        val userId = authRepository.getCurrentUserId()
            ?: return flowOf(Result.Error(Exception(Constants.ERROR_NOT_AUTHENTICATED)))

        return exerciseRepository.getAllExercisesForUser(userId).map { exercisesResult ->
            when (exercisesResult) {
                is Result.Success -> {
                    val checklist = generateChecklist(exercisesResult.data)
                    Result.Success(checklist)
                }
                is Result.Error -> exercisesResult
                is Result.Loading -> exercisesResult
            }
        }
    }

    private fun generateChecklist(exercises: List<Exercise>): List<ChecklistItem> {
        // Group equipment across all exercises
        val equipmentMap = mutableMapOf<String, MutableList<String>>()

        exercises.forEach { exercise ->
            exercise.equipment.forEach { equipment ->
                val normalizedEquipment = equipment.trim().lowercase()
                    .replaceFirstChar { it.uppercase() }

                if (normalizedEquipment.isNotBlank()) {
                    equipmentMap.getOrPut(normalizedEquipment) { mutableListOf() }
                        .add(exercise.routineId)
                }
            }
        }

        // Convert to ChecklistItems sorted by count (descending)
        return equipmentMap.map { (equipment, routineIds) ->
            ChecklistItem(
                equipment = equipment,
                count = routineIds.size,
                routines = routineIds.distinct()
            )
        }.sortedByDescending { it.count }
    }
}
