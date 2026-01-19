package com.aayushKumarDev.fitlife.ui.checklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aayushKumarDev.fitlife.data.model.ChecklistItem
import com.aayushKumarDev.fitlife.domain.model.Result
import com.aayushKumarDev.fitlife.domain.usecase.checklist.GenerateChecklistUseCase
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
 * ViewModel for the Checklist screen.
 * Handles equipment checklist generation and display.
 */
@HiltViewModel
class ChecklistViewModel @Inject constructor(
    private val generateChecklistUseCase: GenerateChecklistUseCase
) : ViewModel() {

    private val _checklistState = MutableStateFlow<UiState<List<ChecklistItem>>>(UiState.Loading)
    val checklistState: StateFlow<UiState<List<ChecklistItem>>> = _checklistState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Track checked items locally (not persisted)
    private val _checkedItems = MutableStateFlow<Set<String>>(emptySet())
    val checkedItems: StateFlow<Set<String>> = _checkedItems.asStateFlow()

    init {
        loadChecklist()
    }

    fun loadChecklist() {
        viewModelScope.launch {
            _checklistState.value = UiState.Loading
            generateChecklistUseCase().collect { result ->
                _checklistState.value = when (result) {
                    is Result.Success -> UiState.Success(result.data)
                    is Result.Error -> UiState.Error(
                        result.exception.message ?: "Failed to generate checklist"
                    )
                    is Result.Loading -> UiState.Loading
                }
                _isRefreshing.value = false
            }
        }
    }

    fun toggleItemChecked(equipment: String) {
        val currentChecked = _checkedItems.value.toMutableSet()
        if (currentChecked.contains(equipment)) {
            currentChecked.remove(equipment)
        } else {
            currentChecked.add(equipment)
        }
        _checkedItems.value = currentChecked
    }

    fun clearAllChecked() {
        _checkedItems.value = emptySet()
    }

    fun checkAll() {
        val state = _checklistState.value
        if (state is UiState.Success) {
            _checkedItems.value = state.data.map { it.equipment }.toSet()
        }
    }

    fun refresh() {
        _isRefreshing.value = true
        loadChecklist()
    }

    fun getChecklistText(): String {
        val state = _checklistState.value
        if (state !is UiState.Success) return ""

        return buildString {
            appendLine("Equipment Checklist:")
            appendLine()
            state.data.forEach { item ->
                val checked = if (_checkedItems.value.contains(item.equipment)) "✓" else "○"
                appendLine("$checked ${item.equipment} (x${item.count})")
            }
        }
    }
}
