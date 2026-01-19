package com.aayushKumarDev.fitlife.ui.exercise

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aayushKumarDev.fitlife.data.model.Exercise
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.repository.ImageRepository
import com.aayushKumarDev.fitlife.domain.usecase.exercise.CreateExerciseUseCase
import com.aayushKumarDev.fitlife.domain.usecase.exercise.DeleteExerciseUseCase
import com.aayushKumarDev.fitlife.domain.usecase.exercise.GetExerciseByIdUseCase
import com.aayushKumarDev.fitlife.domain.usecase.exercise.GetExercisesUseCase
import com.aayushKumarDev.fitlife.domain.usecase.exercise.ToggleExerciseDoneUseCase
import com.aayushKumarDev.fitlife.domain.usecase.exercise.UpdateExerciseUseCase
import java.util.UUID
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
 * ViewModel for exercise-related screens.
 * Handles exercise list, detail, and CRUD operations.
 */
@HiltViewModel
class ExerciseViewModel @Inject constructor(
    private val getExercisesUseCase: GetExercisesUseCase,
    private val getExerciseByIdUseCase: GetExerciseByIdUseCase,
    private val createExerciseUseCase: CreateExerciseUseCase,
    private val updateExerciseUseCase: UpdateExerciseUseCase,
    private val deleteExerciseUseCase: DeleteExerciseUseCase,
    private val toggleExerciseDoneUseCase: ToggleExerciseDoneUseCase,
    private val imageRepository: ImageRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _exercisesState = MutableStateFlow<UiState<List<Exercise>>>(UiState.Loading)
    val exercisesState: StateFlow<UiState<List<Exercise>>> = _exercisesState.asStateFlow()

    private val _selectedExercise = MutableStateFlow<UiState<Exercise>>(UiState.Idle)
    val selectedExercise: StateFlow<UiState<Exercise>> = _selectedExercise.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Form state for add/edit
    private val _exerciseName = MutableStateFlow("")
    val exerciseName: StateFlow<String> = _exerciseName.asStateFlow()

    private val _exerciseInstructions = MutableStateFlow("")
    val exerciseInstructions: StateFlow<String> = _exerciseInstructions.asStateFlow()

    private val _exerciseEquipment = MutableStateFlow("")
    val exerciseEquipment: StateFlow<String> = _exerciseEquipment.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    // Image state
    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _existingImageUrl = MutableStateFlow<String?>(null)
    val existingImageUrl: StateFlow<String?> = _existingImageUrl.asStateFlow()

    // Current routine context
    private var currentRoutineId: String? = null
    private var editingExerciseId: String? = null

    init {
        savedStateHandle.get<String>(Constants.NAV_ARG_ROUTINE_ID)?.let { routineId ->
            currentRoutineId = routineId
            loadExercises(routineId)
        }
        savedStateHandle.get<String>(Constants.NAV_ARG_EXERCISE_ID)?.let { exerciseId ->
            currentRoutineId?.let { routineId ->
                loadExercise(routineId, exerciseId)
            }
        }
    }

    fun loadExercises(routineId: String) {
        currentRoutineId = routineId
        viewModelScope.launch {
            _exercisesState.value = UiState.Loading
            getExercisesUseCase(routineId).collect { result ->
                _exercisesState.value = when (result) {
                    is Result.Success -> UiState.Success(result.data)
                    is Result.Error -> UiState.Error(
                        result.exception.message ?: Constants.ERROR_EXERCISE_LOAD
                    )
                    is Result.Loading -> UiState.Loading
                }
                _isRefreshing.value = false
            }
        }
    }

    fun loadExercise(routineId: String, exerciseId: String) {
        currentRoutineId = routineId
        viewModelScope.launch {
            _selectedExercise.value = UiState.Loading
            when (val result = getExerciseByIdUseCase(routineId, exerciseId)) {
                is Result.Success -> {
                    _selectedExercise.value = UiState.Success(result.data)
                    // Populate form fields for editing
                    _exerciseName.value = result.data.name
                    _exerciseInstructions.value = result.data.instructions
                    _exerciseEquipment.value = result.data.equipment.joinToString(", ")
                    _existingImageUrl.value = result.data.imageUrl
                    editingExerciseId = result.data.id
                }
                is Result.Error -> {
                    _selectedExercise.value = UiState.Error(
                        result.exception.message ?: Constants.ERROR_EXERCISE_NOT_FOUND
                    )
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: Constants.ERROR_EXERCISE_NOT_FOUND
                        )
                    )
                }
                is Result.Loading -> {
                    _selectedExercise.value = UiState.Loading
                }
            }
        }
    }

    fun onExerciseNameChange(name: String) {
        _exerciseName.value = name
    }

    fun onExerciseInstructionsChange(instructions: String) {
        _exerciseInstructions.value = instructions
    }

    fun onExerciseEquipmentChange(equipment: String) {
        _exerciseEquipment.value = equipment
    }

    fun onImageSelected(uri: Uri?) {
        _selectedImageUri.value = uri
    }

    fun removeImage() {
        _selectedImageUri.value = null
        _existingImageUrl.value = null
    }

    fun saveExercise() {
        val routineId = currentRoutineId ?: return

        viewModelScope.launch {
            _isSaving.value = true

            val equipmentList = _exerciseEquipment.value
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }

            // Handle image upload if a new image is selected
            var imageUrl: String? = _existingImageUrl.value
            val selectedUri = _selectedImageUri.value
            if (selectedUri != null) {
                val imagePath = "exercises/${UUID.randomUUID()}.jpg"
                when (val uploadResult = imageRepository.uploadImage(selectedUri, imagePath)) {
                    is Result.Success -> {
                        imageUrl = uploadResult.data
                    }
                    is Result.Error -> {
                        _isSaving.value = false
                        _uiEvent.emit(UiEvent.ShowSnackbar("Failed to upload image"))
                        return@launch
                    }
                    is Result.Loading -> { /* No-op */ }
                }
            }

            val result = if (editingExerciseId != null) {
                // Update existing exercise
                val currentExercise = (_selectedExercise.value as? UiState.Success)?.data
                if (currentExercise != null) {
                    updateExerciseUseCase(
                        routineId = routineId,
                        exercise = currentExercise.copy(
                            name = _exerciseName.value,
                            instructions = _exerciseInstructions.value,
                            equipment = equipmentList,
                            imageUrl = imageUrl
                        )
                    )
                } else {
                    Result.Error(Exception(Constants.ERROR_EXERCISE_NOT_FOUND))
                }
            } else {
                // Create new exercise
                createExerciseUseCase(
                    routineId = routineId,
                    name = _exerciseName.value,
                    instructions = _exerciseInstructions.value,
                    equipment = equipmentList,
                    imageUrl = imageUrl
                )
            }

            _isSaving.value = false

            when (result) {
                is Result.Success -> {
                    val message = if (editingExerciseId != null) {
                        Constants.SUCCESS_EXERCISE_UPDATED
                    } else {
                        Constants.SUCCESS_EXERCISE_CREATED
                    }
                    _uiEvent.emit(UiEvent.ShowSnackbar(message))
                    _uiEvent.emit(UiEvent.NavigateBack)
                    clearForm()
                }
                is Result.Error -> {
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: "Failed to save exercise"
                        )
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }

    fun deleteExercise(exerciseId: String) {
        val routineId = currentRoutineId ?: return

        viewModelScope.launch {
            when (val result = deleteExerciseUseCase(routineId, exerciseId)) {
                is Result.Success -> {
                    _uiEvent.emit(UiEvent.ShowSnackbar(Constants.SUCCESS_EXERCISE_DELETED))
                    _uiEvent.emit(UiEvent.NavigateBack)
                }
                is Result.Error -> {
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: Constants.ERROR_EXERCISE_DELETE
                        )
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }

    fun toggleDone(exercise: Exercise) {
        val routineId = currentRoutineId ?: return

        viewModelScope.launch {
            val newDoneState = !exercise.done
            when (val result = toggleExerciseDoneUseCase(routineId, exercise.id, newDoneState)) {
                is Result.Success -> {
                    // State will be updated via the Flow listener
                }
                is Result.Error -> {
                    _uiEvent.emit(
                        UiEvent.ShowSnackbar(
                            result.exception.message ?: "Failed to update exercise"
                        )
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }

    fun refresh() {
        currentRoutineId?.let { routineId ->
            _isRefreshing.value = true
            loadExercises(routineId)
        }
    }

    fun clearForm() {
        _exerciseName.value = ""
        _exerciseInstructions.value = ""
        _exerciseEquipment.value = ""
        _selectedImageUri.value = null
        _existingImageUrl.value = null
        editingExerciseId = null
    }

    fun prepareForEdit(exercise: Exercise) {
        _exerciseName.value = exercise.name
        _exerciseInstructions.value = exercise.instructions
        _exerciseEquipment.value = exercise.equipment.joinToString(", ")
        editingExerciseId = exercise.id
    }

    fun prepareForNew() {
        clearForm()
    }

    fun setRoutineId(routineId: String) {
        currentRoutineId = routineId
    }
}
