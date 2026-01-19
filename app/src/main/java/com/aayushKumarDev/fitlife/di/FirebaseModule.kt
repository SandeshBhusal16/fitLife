package com.aayushKumarDev.fitlife.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.storage.FirebaseStorage
import com.aayushKumarDev.fitlife.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that provides Firebase service instances.
 *
 * All Firebase instances are scoped as Singletons to ensure
 * a single instance is shared across the entire application.
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    /**
     * Provides a singleton instance of FirebaseAuth.
     *
     * @return FirebaseAuth instance for authentication operations
     */
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    /**
     * Provides a singleton instance of FirebaseFirestore with offline persistence enabled.
     *
     * Offline persistence allows the app to work without an internet connection.
     * Data is cached locally and automatically synced when connectivity is restored.
     *
     * @return FirebaseFirestore instance configured with offline support
     */
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance().apply {
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)  // Enable offline persistence
                .setCacheSizeBytes(Constants.FIRESTORE_CACHE_SIZE_BYTES)
                .build()
        }
    }

    /**
     * Provides a singleton instance of FirebaseStorage.
     *
     * @return FirebaseStorage instance for file uploads/downloads
     */
    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage {
        return FirebaseStorage.getInstance()
    }
}
