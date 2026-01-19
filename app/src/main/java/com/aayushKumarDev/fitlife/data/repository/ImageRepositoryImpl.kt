package com.aayushKumarDev.fitlife.data.repository

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.ImageRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ImageRepository using Firebase Storage.
 */
@Singleton
class ImageRepositoryImpl @Inject constructor(
    private val storage: FirebaseStorage
) : ImageRepository {

    override suspend fun uploadImage(uri: Uri, path: String): Result<String> {
        return try {
            val ref = storage.reference.child(path)
            ref.putFile(uri).await()
            val downloadUrl = ref.downloadUrl.await()
            Result.Success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.Error(Exception("Failed to upload image: ${e.message}"))
        }
    }

    override suspend fun deleteImage(url: String): Result<Unit> {
        return try {
            val ref = storage.getReferenceFromUrl(url)
            ref.delete().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            // Ignore deletion errors (image may already be deleted)
            Result.Success(Unit)
        }
    }
}
