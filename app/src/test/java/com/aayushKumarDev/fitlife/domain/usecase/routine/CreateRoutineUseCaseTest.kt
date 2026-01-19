package com.aayushKumarDev.fitlife.domain.usecase.routine

import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.AuthRepository
import com.aayushKumarDev.fitlife.domain.repository.RoutineRepository
import com.aayushKumarDev.fitlife.util.Constants
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for CreateRoutineUseCase.
 */
class CreateRoutineUseCaseTest {

    private lateinit var routineRepository: RoutineRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var createRoutineUseCase: CreateRoutineUseCase

    @Before
    fun setUp() {
        routineRepository = mockk()
        authRepository = mockk()
        createRoutineUseCase = CreateRoutineUseCase(routineRepository, authRepository)
    }

    @Test
    fun `createRoutine with valid data returns success`() = runTest {
        // Given
        val name = "Morning Workout"
        val description = "A great way to start the day"
        val userId = "user123"
        val routineId = "routine123"

        every { authRepository.getCurrentUserId() } returns userId
        coEvery { routineRepository.createRoutine(any()) } returns Result.Success(routineId)

        // When
        val result = createRoutineUseCase(name, description)

        // Then
        assertTrue(result is Result.Success)
        assertEquals(routineId, (result as Result.Success).data)
    }

    @Test
    fun `createRoutine with empty name returns error`() = runTest {
        // Given
        every { authRepository.getCurrentUserId() } returns "user123"

        // When
        val result = createRoutineUseCase("", "Description")

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_EMPTY_ROUTINE_NAME, (result as Result.Error).exception.message)
    }

    @Test
    fun `createRoutine with blank name returns error`() = runTest {
        // Given
        every { authRepository.getCurrentUserId() } returns "user123"

        // When
        val result = createRoutineUseCase("   ", "Description")

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_EMPTY_ROUTINE_NAME, (result as Result.Error).exception.message)
    }

    @Test
    fun `createRoutine with name too long returns error`() = runTest {
        // Given
        val longName = "a".repeat(Constants.MAX_ROUTINE_NAME_LENGTH + 1)
        every { authRepository.getCurrentUserId() } returns "user123"

        // When
        val result = createRoutineUseCase(longName, "Description")

        // Then
        assertTrue(result is Result.Error)
        assertTrue((result as Result.Error).exception.message!!.contains("too long"))
    }

    @Test
    fun `createRoutine with description too long returns error`() = runTest {
        // Given
        val longDescription = "a".repeat(Constants.MAX_ROUTINE_DESCRIPTION_LENGTH + 1)
        every { authRepository.getCurrentUserId() } returns "user123"

        // When
        val result = createRoutineUseCase("Valid Name", longDescription)

        // Then
        assertTrue(result is Result.Error)
        assertTrue((result as Result.Error).exception.message!!.contains("too long"))
    }

    @Test
    fun `createRoutine when not authenticated returns error`() = runTest {
        // Given
        every { authRepository.getCurrentUserId() } returns null

        // When
        val result = createRoutineUseCase("Valid Name", "Description")

        // Then
        assertTrue(result is Result.Error)
        assertEquals(Constants.ERROR_NOT_AUTHENTICATED, (result as Result.Error).exception.message)
    }

    @Test
    fun `createRoutine trims name and description`() = runTest {
        // Given
        val name = "  Morning Workout  "
        val description = "  Description  "
        val userId = "user123"
        val routineSlot = slot<com.aayushKumarDev.fitlife.data.model.Routine>()

        every { authRepository.getCurrentUserId() } returns userId
        coEvery { routineRepository.createRoutine(capture(routineSlot)) } returns Result.Success("routine123")

        // When
        createRoutineUseCase(name, description)

        // Then
        assertEquals("Morning Workout", routineSlot.captured.name)
        assertEquals("Description", routineSlot.captured.description)
    }

    @Test
    fun `createRoutine sets correct userId`() = runTest {
        // Given
        val userId = "user123"
        val routineSlot = slot<com.aayushKumarDev.fitlife.data.model.Routine>()

        every { authRepository.getCurrentUserId() } returns userId
        coEvery { routineRepository.createRoutine(capture(routineSlot)) } returns Result.Success("routine123")

        // When
        createRoutineUseCase("Workout", "Description")

        // Then
        assertEquals(userId, routineSlot.captured.createdBy)
    }
}
