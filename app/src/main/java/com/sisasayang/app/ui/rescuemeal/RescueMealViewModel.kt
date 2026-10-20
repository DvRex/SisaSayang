package com.sisasayang.app.ui.rescuemeal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisasayang.app.domain.model.RecipeExecutionDeduction
import com.sisasayang.app.domain.model.RecipeExecutionResult
import com.sisasayang.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

sealed class RecipeExecutionUiState {
    object Idle : RecipeExecutionUiState()
    object Executing : RecipeExecutionUiState()
    data class Success(val result: RecipeExecutionResult.Success) : RecipeExecutionUiState()
    data class Error(val message: String) : RecipeExecutionUiState()
}

class RescueMealViewModel(
    private val foodRepository: FoodRepository
) : ViewModel() {

    private val _executionState = MutableStateFlow<RecipeExecutionUiState>(RecipeExecutionUiState.Idle)
    val executionState: StateFlow<RecipeExecutionUiState> = _executionState.asStateFlow()

    private val isExecuting = AtomicBoolean(false)

    fun executeRecipe(
        recipeName: String,
        deductions: List<RecipeExecutionDeduction>
    ) {
        // Debounce / rapid-tap protection: atomic lock
        if (!isExecuting.compareAndSet(false, true)) {
            return
        }

        if (deductions.isEmpty()) {
            _executionState.value = RecipeExecutionUiState.Error("Tidak ada bahan yang dipilih untuk dimasak.")
            isExecuting.set(false)
            return
        }

        _executionState.value = RecipeExecutionUiState.Executing

        viewModelScope.launch {
            try {
                val result = foodRepository.executeRecipeRescue(
                    recipeName = recipeName,
                    deductions = deductions
                )
                when (result) {
                    is RecipeExecutionResult.Success -> {
                        _executionState.value = RecipeExecutionUiState.Success(result)
                    }
                    is RecipeExecutionResult.Failure -> {
                        _executionState.value = RecipeExecutionUiState.Error(result.message)
                    }
                }
            } catch (e: Exception) {
                _executionState.value = RecipeExecutionUiState.Error(
                    e.localizedMessage ?: "Terjadi kesalahan saat memproses eksekusi resep."
                )
            } finally {
                isExecuting.set(false)
            }
        }
    }

    fun dismissExecutionDialog() {
        _executionState.value = RecipeExecutionUiState.Idle
    }
}
