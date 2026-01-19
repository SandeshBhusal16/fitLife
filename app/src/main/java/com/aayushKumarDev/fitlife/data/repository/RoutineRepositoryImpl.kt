package com.aayushKumarDev.fitlife.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.aayushKumarDev.fitlife.data.model.Routine
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.RoutineRepository
import com.aayushKumarDev.fitlife.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of RoutineRepository using Firebase Firestore.
 */
@Singleton
class RoutineRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : RoutineRepository {

    private val routinesCollection = firestore.collection(Constants.COLLECTION_ROUTINES)

    override fun getRoutines(userId: String): Flow<Result<List<Routine>>> = callbackFlow {
        val listenerRegistration = routinesCollection
            .whereEqualTo("createdBy", userId)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(Exception(error.message ?: Constants.ERROR_ROUTINE_LOAD)))
                    return@addSnapshotListener
                }

                val routines = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Routine::class.java)
                } ?: emptyList()

                trySend(Result.Success(routines))
            }

        awaitClose { listenerRegistration.remove() }
    }

    override suspend fun getRoutineById(routineId: String): Result<Routine> {
        return try {
            val document = routinesCollection.document(routineId).get().await()
            val routine = document.toObject(Routine::class.java)
            if (routine != null) {
                Result.Success(routine)
            } else {
                Result.Error(Exception(Constants.ERROR_ROUTINE_NOT_FOUND))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun createRoutine(routine: Routine): Result<String> {
        return try {
            val documentRef = routinesCollection.document()
            val routineWithId = routine.copy(id = documentRef.id)
            documentRef.set(routineWithId).await()
            Result.Success(documentRef.id)
        } catch (e: Exception) {
            Result.Error(Exception(Constants.ERROR_ROUTINE_CREATE))
        }
    }

    override suspend fun updateRoutine(routine: Routine): Result<Unit> {
        return try {
            val updatedRoutine = routine.copy(updatedAt = System.currentTimeMillis())
            routinesCollection.document(routine.id).set(updatedRoutine).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception(Constants.ERROR_ROUTINE_UPDATE))
        }
    }

    override suspend fun deleteRoutine(routineId: String): Result<Unit> {
        return try {
            // Delete all exercises in the routine first
            val exercisesSnapshot = routinesCollection
                .document(routineId)
                .collection(Constants.COLLECTION_EXERCISES)
                .get()
                .await()

            // Batch delete exercises
            val batch = firestore.batch()
            exercisesSnapshot.documents.forEach { doc ->
                batch.delete(doc.reference)
            }

            // Delete the routine
            batch.delete(routinesCollection.document(routineId))
            batch.commit().await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception(Constants.ERROR_ROUTINE_DELETE))
        }
    }

    override fun searchRoutines(userId: String, query: String): Flow<Result<List<Routine>>> = callbackFlow {
        val listenerRegistration = routinesCollection
            .whereEqualTo("createdBy", userId)
            .orderBy("name")
            .startAt(query)
            .endAt(query + "\uf8ff")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(Exception(error.message ?: Constants.ERROR_ROUTINE_LOAD)))
                    return@addSnapshotListener
                }

                val routines = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Routine::class.java)
                } ?: emptyList()

                trySend(Result.Success(routines))
            }

        awaitClose { listenerRegistration.remove() }
    }
}
