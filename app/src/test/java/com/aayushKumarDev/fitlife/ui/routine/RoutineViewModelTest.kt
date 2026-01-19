package com.aayushKumarDev.fitlife.ui.routine

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.aayushKumarDev.fitlife.data.model.Routine
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.usecase.routine.CreateRoutineUseCase
import com.aayushKumarDev.fitlife.domain.usecase.routine.DeleteRoutineUseCase
import com.aayushKumarDev.fitlife.domain.usecase.routine.GetRoutineByIdUseCase
import com.aayushKumarDev.fitlife.domain.usecase.routine.GetRoutinesUseCase
import com.aayushKumarDev.fitlife.domain.usecase.routine.UpdateRoutineUseCase
import com.aayushKumarDev.fitlife.ui.state.UiEvent
import com.aayushKumarDev.fitlife.ui.state.UiState
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for RoutineViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RoutineViewModelTest {

    private lateinit var getRoutinesUseCase: GetRoutinesUseCase
    private lateinit var getRoutineByIdUseCase: GetRoutineByIdUseCase
    private lateinit var createRoutineUseCase: CreateRoutineUseCase
    private lateinit var updateRoutineUseCase: UpdateRoutineUseCase
    private lateinit var deleteRoutineUseCase: DeleteRoutineUseCase
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: RoutineViewModel

    private val testDispatcher = StandardTestDispatcher()

    private val testRoutines = listOf(
        Routine(id = "1", name = "Morning Workout", description = "Start the day right", createdBy = "user1"),
        Routine(id = "2", name = "Evening Stretch", description = "Wind down", createdBy = "user1")
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        getRoutinesUseCase = mockk()
        getRoutineByIdUseCase = mockk()
        createRoutineUseCase = mockk()
        updateRoutineUseCase = mockk()
        deleteRoutineUseCase = mockk()
        savedStateHandle = mockk()

        every { savedStateHandle.get<String>(any()) } returns null
        every { getRoutinesUseCase() } returns flowOf(Result.Success(testRoutines))

        viewModel = RoutineViewModel(
            getRoutinesUseCase,
            getRoutineByIdUseCase,
            createRoutineUseCase,
            updateRoutineUseCase,
            deleteRoutineUseCase,
            savedStateHandle
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadRoutines success updates state with routines`() = runTest {
        // When
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.routinesState.value
        assertTrue(state is UiState.Success)
        assertEquals(testRoutines, (state as UiState.Success).data)
    }

    @Test
    fun `loadRoutines error updates state with error`() = runTest {
        // Given
        val errorMessage = "Failed to load"
        every { getRoutinesUseCase() } returns flowOf(Result.Error(Exception(errorMessage)))

        // Create new viewModel to trigger loadRoutines
        viewModel = RoutineViewModel(
            getRoutinesUseCase,
            getRoutineByIdUseCase,
            createRoutineUseCase,
            updateRoutineUseCase,
            deleteRoutineUseCase,
            savedStateHandle
        )
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.routinesState.value
        assertTrue(state is UiState.Error)
        assertEquals(errorMessage, (state as UiState.Error).message)
    }

    @Test
    fun `loadRoutine success updates selected routine`() = runTest {
        // Given
        val routine = testRoutines[0]
        coEvery { getRoutineByIdUseCase("1") } returns Result.Success(routine)

        // When
        viewModel.loadRoutine("1")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.selectedRoutine.value
        assertTrue(state is UiState.Success)
        assertEquals(routine, (state as UiState.Success).data)
        assertEquals(routine.name, viewModel.routineName.value)
        assertEquals(routine.description, viewModel.routineDescription.value)
    }

    @Test
    fun `onRoutineNameChange updates name state`() = runTest {
        // When
        viewModel.onRoutineNameChange("New Routine Name")

        // Then
        assertEquals("New Routine Name", viewModel.routineName.value)
    }

    @Test
    fun `onRoutineDescriptionChange updates description state`() = runTest {
        // When
        viewModel.onRoutineDescriptionChange("New Description")

        // Then
        assertEquals("New Description", viewModel.routineDescription.value)
    }

    @Test
    fun `saveRoutine creates new routine when no editing id`() = runTest {
        // Given
        viewModel.onRoutineNameChange("New Workout")
        viewModel.onRoutineDescriptionChange("Description")
        coEvery { createRoutineUseCase("New Workout", "Description") } returns Result.Success("routine123")

        viewModel.uiEvent.test {
            // When
            viewModel.saveRoutine()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            val snackbarEvent = awaitItem()
            assertTrue(snackbarEvent is UiEvent.ShowSnackbar)
            val navigateEvent = awaitItem()
            assertTrue(navigateEvent is UiEvent.NavigateBack)
        }
    }

    @Test
    fun `deleteRoutine success emits events`() = runTest {
        // Given
        coEvery { deleteRoutineUseCase("routine1") } returns Result.Success(Unit)

        viewModel.uiEvent.test {
            // When
            viewModel.deleteRoutine("routine1")
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            val snackbarEvent = awaitItem()
            assertTrue(snackbarEvent is UiEvent.ShowSnackbar)
            val navigateEvent = awaitItem()
            assertTrue(navigateEvent is UiEvent.NavigateBack)
        }
    }

    @Test
    fun `clearForm resets form state`() = runTest {
        // Given
        viewModel.onRoutineNameChange("Test")
        viewModel.onRoutineDescriptionChange("Description")

        // When
        viewModel.clearForm()

        // Then
        assertEquals("", viewModel.routineName.value)
        assertEquals("", viewModel.routineDescription.value)
    }

    @Test
    fun `prepareForNew clears form`() = runTest {
        // Given
        viewModel.onRoutineNameChange("Test")
        viewModel.onRoutineDescriptionChange("Description")

        // When
        viewModel.prepareForNew()

        // Then
        assertEquals("", viewModel.routineName.value)
        assertEquals("", viewModel.routineDescription.value)
    }

    @Test
    fun `prepareForEdit populates form with routine data`() = runTest {
        // Given
        val routine = Routine(id = "1", name = "Workout", description = "Desc", createdBy = "user1")

        // When
        viewModel.prepareForEdit(routine)

        // Then
        assertEquals("Workout", viewModel.routineName.value)
        assertEquals("Desc", viewModel.routineDescription.value)
    }

    @Test
    fun `refresh sets isRefreshing and reloads`() = runTest {
        // When
        viewModel.refresh()

        // Then
        assertTrue(viewModel.isRefreshing.value)

        // After load completes
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(false, viewModel.isRefreshing.value)
    }
}
