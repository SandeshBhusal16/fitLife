package com.aayushKumarDev.fitlife.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.aayushKumarDev.fitlife.data.model.Exercise
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.ExerciseRepository
import com.aayushKumarDev.fitlife.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ExerciseRepository using Firebase Firestore.
 */
@Singleton
class ExerciseRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ExerciseRepository {

    private fun exercisesCollection(routineId: String) =
        firestore.collection(Constants.COLLECTION_ROUTINES)
            .document(routineId)
            .collection(Constants.COLLECTION_EXERCISES)

    override fun getExercises(routineId: String): Flow<Result<List<Exercise>>> = callbackFlow {
        val listenerRegistration = exercisesCollection(routineId)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(Exception(error.message ?: Constants.ERROR_EXERCISE_LOAD)))
                    return@addSnapshotListener
                }

                val exercises = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Exercise::class.java)?.copy(routineId = routineId)
                } ?: emptyList()

                trySend(Result.Success(exercises))
            }

        awaitClose { listenerRegistration.remove() }
    }

    override suspend fun getExerciseById(routineId: String, exerciseId: String): Result<Exercise> {
        return try {
            val document = exercisesCollection(routineId).document(exerciseId).get().await()
            val exercise = document.toObject(Exercise::class.java)?.copy(routineId = routineId)
            if (exercise != null) {
                Result.Success(exercise)
            } else {
                Result.Error(Exception(Constants.ERROR_EXERCISE_NOT_FOUND))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun createExercise(routineId: String, exercise: Exercise): Result<String> {
        return try {
            val documentRef = exercisesCollection(routineId).document()
            val exerciseWithId = exercise.copy(id = documentRef.id, routineId = routineId)
            documentRef.set(exerciseWithId).await()

            // Update routine's updatedAt timestamp
            updateRoutineTimestamp(routineId)

            Result.Success(documentRef.id)
        } catch (e: Exception) {
            Result.Error(Exception(Constants.ERROR_EXERCISE_CREATE))
        }
    }

    override suspend fun updateExercise(routineId: String, exercise: Exercise): Result<Unit> {
        return try {
            val updatedExercise = exercise.copy(updatedAt = System.currentTimeMillis())
            exercisesCollection(routineId).document(exercise.id).set(updatedExercise).await()

            // Update routine's updatedAt timestamp
            updateRoutineTimestamp(routineId)

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception(Constants.ERROR_EXERCISE_UPDATE))
        }
    }

    override suspend fun deleteExercise(routineId: String, exerciseId: String): Result<Unit> {
        return try {
            exercisesCollection(routineId).document(exerciseId).delete().await()

            // Update routine's updatedAt timestamp
            updateRoutineTimestamp(routineId)

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception(Constants.ERROR_EXERCISE_DELETE))
        }
    }

    override suspend fun toggleExerciseDone(
        routineId: String,
        exerciseId: String,
        isDone: Boolean
    ): Result<Unit> {
        return try {
            exercisesCollection(routineId).document(exerciseId)
                .update(
                    mapOf(
                        "done" to isDone,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to update exercise status"))
        }
    }

    override fun getAllExercisesForUser(userId: String): Flow<Result<List<Exercise>>> = callbackFlow {
        // First, get all routines for the user
        val routinesListener = firestore.collection(Constants.COLLECTION_ROUTINES)
            .whereEqualTo("createdBy", userId)
            .addSnapshotListener { routinesSnapshot, routinesError ->
                if (routinesError != null) {
                    trySend(Result.Error(Exception(routinesError.message ?: Constants.ERROR_EXERCISE_LOAD)))
                    return@addSnapshotListener
                }

                val routineIds = routinesSnapshot?.documents?.map { it.id } ?: emptyList()

                if (routineIds.isEmpty()) {
                    trySend(Result.Success(emptyList()))
                    return@addSnapshotListener
                }

                // Collect exercises from all routines
                val allExercises = mutableListOf<Exercise>()
                var completedCount = 0

                routineIds.forEach { routineId ->
                    exercisesCollection(routineId).get()
                        .addOnSuccessListener { exercisesSnapshot ->
                            val exercises = exercisesSnapshot.documents.mapNotNull { doc ->
                                doc.toObject(Exercise::class.java)?.copy(routineId = routineId)
                            }
                            allExercises.addAll(exercises)
                            completedCount++

                            if (completedCount == routineIds.size) {
                                trySend(Result.Success(allExercises.toList()))
                            }
                        }
                        .addOnFailureListener { e ->
                            completedCount++
                            if (completedCount == routineIds.size) {
                                trySend(Result.Success(allExercises.toList()))
                            }
                        }
                }
            }

        awaitClose { routinesListener.remove() }
    }

    override suspend fun resetAllExercises(routineId: String): Result<Unit> {
        return try {
            val exercisesSnapshot = exercisesCollection(routineId).get().await()

            val batch = firestore.batch()
            exercisesSnapshot.documents.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf(
                        "done" to false,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
            }
            batch.commit().await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to reset exercises"))
        }
    }

    private suspend fun updateRoutineTimestamp(routineId: String) {
        try {
            firestore.collection(Constants.COLLECTION_ROUTINES)
                .document(routineId)
                .update("updatedAt", System.currentTimeMillis())
                .await()
        } catch (e: Exception) {
            // Ignore timestamp update failures
        }
    }
}
