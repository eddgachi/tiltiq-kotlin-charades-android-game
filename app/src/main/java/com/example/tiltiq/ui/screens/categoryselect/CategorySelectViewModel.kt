package com.example.tiltiq.ui.screens.categoryselect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.model.enums.Difficulty
import com.example.tiltiq.domain.repository.CategoryInfo
import com.example.tiltiq.domain.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategorySelectUiState(
    val categories: List<CategoryInfo> = emptyList(),
    val selectedCategories: Set<String> = emptySet(),
    val difficulty: Difficulty = Difficulty.EASY
)

@HiltViewModel
class CategorySelectViewModel @Inject constructor(
    private val wordRepository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategorySelectUiState())
    val uiState: StateFlow<CategorySelectUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val categories = wordRepository.getCategories()
            _uiState.value = _uiState.value.copy(
                categories = categories,
                selectedCategories = categories.take(1).map { it.name }.toSet()
            )
        }
    }

    fun toggleCategory(name: String) {
        val current = _uiState.value.selectedCategories
        _uiState.value = _uiState.value.copy(
            selectedCategories = if (name in current) current - name else current + name
        )
    }

    fun setDifficulty(difficulty: Difficulty) {
        _uiState.value = _uiState.value.copy(difficulty = difficulty)
    }

    fun canStart(): Boolean = _uiState.value.selectedCategories.isNotEmpty()
}
