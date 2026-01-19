package com.aayushKumarDev.fitlife.domain.repository

import android.net.Uri
import com.aayushKumarDev.fitlife.domain.model.Result

/**
 * Repository interface for image storage operations.
 */
interface ImageRepository {
    /**
     * Uploads an image to Firebase Storage.
     *
     * @param uri The local URI of the image to upload
     * @param path The storage path where the image will be saved
     * @return Result containing the download URL on success
     */
    suspend fun uploadImage(uri: Uri, path: String): Result<String>

    /**
     * Deletes an image from Firebase Storage.
     *
     * @param url The download URL of the image to delete
     * @return Result indicating success or failure
     */
    suspend fun deleteImage(url: String): Result<Unit>
}
