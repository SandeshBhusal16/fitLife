package com.aayushKumarDev.fitlife.di

import com.aayushKumarDev.fitlife.data.repository.AuthRepositoryImpl
import com.aayushKumarDev.fitlife.data.repository.ExerciseRepositoryImpl
import com.aayushKumarDev.fitlife.data.repository.ImageRepositoryImpl
import com.aayushKumarDev.fitlife.data.repository.RoutineRepositoryImpl
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.domain.repository.ExerciseRepository
import com.aayushKumarDev.fitlife.domain.repository.ImageRepository
import com.aayushKumarDev.fitlife.domain.repository.RoutineRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that binds repository interfaces to their implementations.
 *
 * Using @Binds instead of @Provides for interface implementations
 * is more efficient as it generates less code.
 *
 * All repositories are scoped as Singletons to maintain consistent
 * state across the application.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /**
     * Binds AuthRepository interface to AuthRepositoryImpl.
     *
     * @param impl The implementation of AuthRepository
     * @return AuthRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    /**
     * Binds RoutineRepository interface to RoutineRepositoryImpl.
     *
     * @param impl The implementation of RoutineRepository
     * @return RoutineRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindRoutineRepository(
        impl: RoutineRepositoryImpl
    ): RoutineRepository

    /**
     * Binds ExerciseRepository interface to ExerciseRepositoryImpl.
     *
     * @param impl The implementation of ExerciseRepository
     * @return ExerciseRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindExerciseRepository(
        impl: ExerciseRepositoryImpl
    ): ExerciseRepository

    /**
     * Binds ImageRepository interface to ImageRepositoryImpl.
     *
     * @param impl The implementation of ImageRepository
     * @return ImageRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindImageRepository(
        impl: ImageRepositoryImpl
    ): ImageRepository
}
