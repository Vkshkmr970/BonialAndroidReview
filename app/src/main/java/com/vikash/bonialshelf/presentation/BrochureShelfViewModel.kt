package com.vikash.bonialshelf.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikash.bonialshelf.domain.Brochure
import com.vikash.bonialshelf.domain.GetBrochuresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ShelfUiState {
    data object Loading : ShelfUiState()
    data object Empty : ShelfUiState()
    data class Success(val brochures: List<Brochure>) : ShelfUiState()
    data class Error(val message: String) : ShelfUiState()
}

@HiltViewModel
class BrochureShelfViewModel @Inject constructor(
    private val getBrochures: GetBrochuresUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<ShelfUiState>(ShelfUiState.Loading)
    val uiState: StateFlow<ShelfUiState> = _uiState.asStateFlow()

    init { load() }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            _uiState.value = ShelfUiState.Loading
            getBrochures()
                .onSuccess { brochures ->
                    _uiState.value = if (brochures.isEmpty()) ShelfUiState.Empty
                                     else ShelfUiState.Success(brochures)
                }
                .onFailure { error ->
                    _uiState.value = ShelfUiState.Error(error.localizedMessage ?: "Unexpected error")
                }
        }
    }
}
