package com.sisasayang.app.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisasayang.app.domain.model.FoodActionResult
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.round

data class FoodDetailUiState(
    val foodItem: FoodItem? = null,
    val isLoading: Boolean = false,
    val isDeleted: Boolean = false,
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null,
    val isArchivedAfterAction: Boolean = false
)

class FoodDetailViewModel(
    private val foodRepository: FoodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodDetailUiState())
    val uiState: StateFlow<FoodDetailUiState> = _uiState.asStateFlow()

    fun loadFood(foodId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            foodRepository.getFoodById(foodId).collect { food ->
                _uiState.update {
                    it.copy(
                        foodItem = food,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun deleteFood(foodId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            foodRepository.deleteFood(foodId)
            _uiState.update { it.copy(isDeleted = true) }
            onSuccess()
        }
    }

    fun recordFoodAction(
        actionType: FoodActionType,
        quantity: Double,
        notes: String? = null,
        onSuccess: (isArchived: Boolean) -> Unit = {}
    ) {
        val currentFood = _uiState.value.foodItem ?: return
        if (_uiState.value.isSubmittingAction) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null) }
            val result = foodRepository.recordAction(
                foodId = currentFood.id,
                actionType = actionType,
                quantity = quantity,
                notes = notes
            )
            when (result) {
                is FoodActionResult.Success -> {
                    val isArchived = result.updatedFood.isArchived
                    val successMsg = "Berhasil mencatat ${actionType.displayName.lowercase()} ${result.action.formattedQuantity} ${result.action.foodName}"
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            actionSuccessMessage = successMsg,
                            isArchivedAfterAction = isArchived
                        )
                    }
                    onSuccess(isArchived)
                }
                is FoodActionResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            actionErrorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun clearActionFeedback() {
        _uiState.update {
            it.copy(
                actionSuccessMessage = null,
                actionErrorMessage = null
            )
        }
    }

    companion object {
        fun calculateEstimatedValue(food: FoodItem, actionQuantity: Double): Long? {
            val purchasePrice = food.purchasePrice ?: return null
            if (purchasePrice == 0L) return 0L
            if (actionQuantity <= 0.0) return 0L
            val currentAllocated = food.allocatedPrice
            val maxAvailable = maxOf(0L, purchasePrice - currentAllocated)
            val isDepleted = (food.quantity - actionQuantity) <= 0.00001
            return if (isDepleted) {
                maxAvailable
            } else {
                val effectiveInitialQty = maxOf(food.initialQuantity, food.quantity)
                val proportion = if (effectiveInitialQty > 0.0) actionQuantity / effectiveInitialQty else 1.0
                val rawVal = proportion * purchasePrice
                minOf(round(rawVal).toLong(), maxAvailable)
            }
        }
    }
}
