package com.aayushKumarDev.fitlife.ui.routine

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aayushKumarDev.fitlife.data.model.Routine
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.usecase.routine.CreateRoutineUseCase
import com.aayushKumarDev.fitlife.domain.usecase.routine.DeleteRoutineUseCase
import com.aayushKumarDev.fitlife.domain.usecase.routine.GetRoutineByIdUseCase
import com.aayushKumarDev.fitlife.domain.usecase.routine.GetRoutinesUseCase
import com.aayushKumarDev.fitlife.domain.usecase.routine.UpdateRoutineUseCase
import com.aayushKumarDev.fitlife.ui.state.UiEvent
import com.aayushKumarDev.fitlife.ui.state.UiState
import com.aayushKumarDev.fitlife.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for routine-related screens.
 * Handles routine list, detail, and CRUD operations.
 */
@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val getRoutinesUseCase: GetRoutinesUseCase,
    private val getRoutineByIdUseCase: GetRoutineByIdUseCase,
    private val createRoutineUseCase: CreateRoutineUseCase,
    private val updateRoutineUseCase: UpdateRoutineUseCase,
    private val deleteRoutineUseCase: DeleteRoutineUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _routinesState = MutableStateFlow<UiState<List<Routine>>>(UiState.Loading)
    val routinesState: StateFlow<UiState<List<Routine>>> = _routinesState.asStateFlow()

    private val _selectedRoutine = MutableStateFlow<UiState<Routine>>(UiState.Idle)
    val selectedRoutine: StateFlow<UiState<Routine>> = _selectedRoutine.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Form state for add/edit
    private val _routineName = MutableStateFlow("")
    val routineName: StateFlow<String> = _routineName.asStateFlow()

    private val _routineDescription = MutableStateFlow("")
    val routineDescription: StateFlow<String> = _routineDescription.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    // Track if we're editing an existing routine
    private var editingRoutineId: String? = null

    init {
        // Check if we have a routineId from navigation
        savedStateHandle.get<String>(Constants.NAV_ARG_ROUTINE_ID)?.let { routineId ->
            loadRoutine(routineId)
        }
        loadRoutines()
    }

    fun loadRoutines() {
        viewModelScope.launch {
            _routinesState.value = UiState.Loading
            getRoutinesUseCase().collect { result ->
                _routinesState.value = when (result) {
                    is Result.Success -> UiState.Success(result.data)
                    is Result.Error -> UiState.Error(
                        result.exception.message ?: Constants.ERROR_ROUTINE_LOAD
                    )
                    is Result.Loading -> UiState.Loading
                }
                _isRefreshing.value = false
            }
        }
    }

    fun loadRoutine(routineId: String) {
        viewModelScope.launch {
            _selectedRoutine.value = UiState.Loading
            when (val result = getRoutineByIdUseCase(routineId)) {
                is Result.Success -> {
                    _selectedRoutine.value = UiState.Success(result.data)
                    // Populate form fields for editing
                    _routineName.value = result.data.name
                    _routineDescription.value = result.data.description
                    editingRoutineId = result.data.id
                }
                is Result.Error -> {
                    _selectedRoutine.value = UiState.Error(
                        result.exception.message ?: Constants.ERROR_ROUTINE_NOT_FOUND
                    )
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: Constants.ERROR_ROUTINE_NOT_FOUND
                        )
                    )
                }
                is Result.Loading -> {
                    _selectedRoutine.value = UiState.Loading
                }
            }
        }
    }

    fun onRoutineNameChange(name: String) {
        _routineName.value = name
    }

    fun onRoutineDescriptionChange(description: String) {
        _routineDescription.value = description
    }

    fun saveRoutine() {
        viewModelScope.launch {
            _isSaving.value = true

            val result = if (editingRoutineId != null) {
                // Update existing routine
                val currentRoutine = (_selectedRoutine.value as? UiState.Success)?.data
                if (currentRoutine != null) {
                    updateRoutineUseCase(
                        currentRoutine.copy(
                            name = _routineName.value,
                            description = _routineDescription.value
                        )
                    )
                } else {
                    Result.Error(Exception(Constants.ERROR_ROUTINE_NOT_FOUND))
                }
            } else {
                // Create new routine
                createRoutineUseCase(_routineName.value, _routineDescription.value)
            }

            _isSaving.value = false

            when (result) {
                is Result.Success -> {
                    val message = if (editingRoutineId != null) {
                        Constants.SUCCESS_ROUTINE_UPDATED
                    } else {
                        Constants.SUCCESS_ROUTINE_CREATED
                    }
                    _uiEvent.emit(UiEvent.ShowSnackbar(message))
                    _uiEvent.emit(UiEvent.NavigateBack)
                    clearForm()
                }
                is Result.Error -> {
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: "Failed to save routine"
                        )
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch {
            when (val result = deleteRoutineUseCase(routineId)) {
                is Result.Success -> {
                    _uiEvent.emit(UiEvent.ShowSnackbar(Constants.SUCCESS_ROUTINE_DELETED))
                    _uiEvent.emit(UiEvent.NavigateBack)
                }
                is Result.Error -> {
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: Constants.ERROR_ROUTINE_DELETE
                        )
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }

    fun refresh() {
        _isRefreshing.value = true
        loadRoutines()
    }

    fun clearForm() {
        _routineName.value = ""
        _routineDescription.value = ""
        editingRoutineId = null
    }

    fun prepareForEdit(routine: Routine) {
        _routineName.value = routine.name
        _routineDescription.value = routine.description
        editingRoutineId = routine.id
    }

    fun prepareForNew() {
        clearForm()
    }
}
