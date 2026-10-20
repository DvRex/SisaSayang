package com.sisasayang.app.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.StorageLocation
import com.sisasayang.app.domain.repository.FoodRepository
import com.sisasayang.app.domain.validator.FoodFormValidationResult
import com.sisasayang.app.domain.validator.FoodInputValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditFoodUiState(
    val foodId: Long = 0L,
    val isEditMode: Boolean = false,
    val name: String = "",
    val category: FoodCategory = FoodCategory.VEGETABLES,
    val quantity: String = "",
    val unit: FoodUnit = FoodUnit.BUAH,
    val storageLocation: StorageLocation = StorageLocation.CHILLER,
    val customLocation: String = "",
    val availableCustomLocations: List<String> = emptyList(),
    val entryDate: Long = System.currentTimeMillis(),
    val expiryDate: Long? = null,
    val hasExpiryDate: Boolean = false,
    val isOpened: Boolean = false,
    val openedDate: Long? = null,
    val hasOpenedExpiryDate: Boolean = false,
    val openedExpiryDate: Long? = null,
    val hasPurchasePrice: Boolean = false,
    val isFreePrice: Boolean = false,
    val purchasePriceText: String = "",
    val notes: String = "",
    val initialQuantity: Double = 0.0,
    val allocatedPrice: Long = 0L,
    val validationErrors: FoodFormValidationResult = FoodFormValidationResult(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
)

class AddEditFoodViewModel(
    private val foodRepository: FoodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditFoodUiState())
    val uiState: StateFlow<AddEditFoodUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            foodRepository.getAllCustomLocations().collect { locations ->
                _uiState.update { it.copy(availableCustomLocations = locations) }
            }
        }
    }

    fun loadFood(foodId: Long) {
        if (foodId <= 0L) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val food = foodRepository.getFoodByIdSync(foodId)
            if (food != null) {
                _uiState.update {
                    it.copy(
                        foodId = food.id,
                        isEditMode = true,
                        name = food.name,
                        category = food.category,
                        quantity = if (food.quantity % 1.0 == 0.0) food.quantity.toLong().toString() else food.quantity.toString(),
                        unit = food.unit,
                        storageLocation = food.storageLocation,
                        customLocation = food.customLocation ?: "",
                        entryDate = food.entryDate,
                        expiryDate = food.expiryDate,
                        hasExpiryDate = food.expiryDate != null,
                        isOpened = food.isOpened,
                        openedDate = food.openedDate,
                        hasOpenedExpiryDate = food.openedExpiryDate != null,
                        openedExpiryDate = food.openedExpiryDate,
                        hasPurchasePrice = food.purchasePrice != null,
                        isFreePrice = food.purchasePrice == 0L,
                        purchasePriceText = if (food.purchasePrice != null && food.purchasePrice > 0L) food.purchasePrice.toString() else "",
                        notes = food.notes ?: "",
                        initialQuantity = food.initialQuantity,
                        allocatedPrice = food.allocatedPrice,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateName(name: String) {
        _uiState.update {
            it.copy(
                name = name,
                validationErrors = it.validationErrors.copy(nameError = null)
            )
        }
    }

    fun updateCategory(category: FoodCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun updateQuantity(quantity: String) {
        _uiState.update {
            it.copy(
                quantity = quantity,
                validationErrors = it.validationErrors.copy(quantityError = null)
            )
        }
    }

    fun updateUnit(unit: FoodUnit) {
        _uiState.update {
            it.copy(
                unit = unit,
                validationErrors = it.validationErrors.copy(quantityError = null)
            )
        }
    }

    fun updateStorageLocation(storageLocation: StorageLocation, customLocation: String = "") {
        _uiState.update {
            it.copy(
                storageLocation = storageLocation,
                customLocation = if (storageLocation == StorageLocation.OTHER) customLocation else "",
                validationErrors = it.validationErrors.copy(customLocationError = null)
            )
        }
    }

    fun updateCustomLocation(customLocation: String) {
        _uiState.update {
            it.copy(
                storageLocation = StorageLocation.OTHER,
                customLocation = customLocation,
                validationErrors = it.validationErrors.copy(customLocationError = null)
            )
        }
    }

    fun updateEntryDate(entryDate: Long) {
        _uiState.update {
            it.copy(
                entryDate = entryDate,
                validationErrors = it.validationErrors.copy(entryDateError = null)
            )
        }
    }

    fun updateHasExpiryDate(hasExpiryDate: Boolean) {
        _uiState.update {
            it.copy(
                hasExpiryDate = hasExpiryDate,
                expiryDate = if (hasExpiryDate) it.expiryDate ?: (it.entryDate + 3 * 86_400_000L) else null,
                validationErrors = it.validationErrors.copy(expiryDateError = null)
            )
        }
    }

    fun updateExpiryDate(expiryDate: Long?) {
        _uiState.update {
            it.copy(
                expiryDate = expiryDate,
                validationErrors = it.validationErrors.copy(expiryDateError = null)
            )
        }
    }

    fun updateIsOpened(isOpened: Boolean) {
        _uiState.update {
            it.copy(
                isOpened = isOpened,
                openedDate = if (isOpened) it.openedDate ?: it.entryDate else null,
                hasOpenedExpiryDate = if (!isOpened) false else it.hasOpenedExpiryDate,
                openedExpiryDate = if (!isOpened) null else it.openedExpiryDate,
                validationErrors = it.validationErrors.copy(
                    openedDateError = null,
                    openedExpiryDateError = null
                )
            )
        }
    }

    fun updateOpenedDate(openedDate: Long) {
        _uiState.update {
            it.copy(
                openedDate = openedDate,
                validationErrors = it.validationErrors.copy(openedDateError = null)
            )
        }
    }

    fun updateHasOpenedExpiryDate(hasOpenedExpiryDate: Boolean) {
        _uiState.update {
            it.copy(
                hasOpenedExpiryDate = hasOpenedExpiryDate,
                openedExpiryDate = if (hasOpenedExpiryDate) it.openedExpiryDate ?: ((it.openedDate ?: it.entryDate) + 3 * 86_400_000L) else null,
                validationErrors = it.validationErrors.copy(openedExpiryDateError = null)
            )
        }
    }

    fun updateOpenedExpiryDate(openedExpiryDate: Long?) {
        _uiState.update {
            it.copy(
                openedExpiryDate = openedExpiryDate,
                validationErrors = it.validationErrors.copy(openedExpiryDateError = null)
            )
        }
    }

    fun updateHasPurchasePrice(hasPurchasePrice: Boolean) {
        _uiState.update {
            it.copy(
                hasPurchasePrice = hasPurchasePrice,
                isFreePrice = false,
                purchasePriceText = if (!hasPurchasePrice) "" else it.purchasePriceText,
                validationErrors = it.validationErrors.copy(purchasePriceError = null)
            )
        }
    }

    fun updateIsFreePrice(isFreePrice: Boolean) {
        _uiState.update {
            it.copy(
                isFreePrice = isFreePrice,
                purchasePriceText = if (isFreePrice) "" else it.purchasePriceText,
                validationErrors = it.validationErrors.copy(purchasePriceError = null)
            )
        }
    }

    fun updatePurchasePriceText(priceText: String) {
        val clean = priceText.filter { it.isDigit() }.take(12)
        _uiState.update {
            it.copy(
                purchasePriceText = clean,
                validationErrors = it.validationErrors.copy(purchasePriceError = null)
            )
        }
    }

    fun updateNotes(notes: String) {
        _uiState.update {
            it.copy(
                notes = notes,
                validationErrors = it.validationErrors.copy(notesError = null)
            )
        }
    }

    fun saveFood(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isSaving) return

        val parsedQty = state.quantity.toDoubleOrNull()
        val parsedExpiry = if (state.hasExpiryDate) state.expiryDate else null
        val parsedOpenedDate = if (state.isOpened) state.openedDate else null
        val parsedOpenedExpiry = if (state.isOpened && state.hasOpenedExpiryDate) state.openedExpiryDate else null
        val parsedPrice: Long? = when {
            !state.hasPurchasePrice -> null
            state.isFreePrice -> 0L
            else -> state.purchasePriceText.toLongOrNull()
        }

        val validationResult = FoodInputValidator.validate(
            name = state.name,
            category = state.category,
            quantity = parsedQty,
            unit = state.unit,
            storageLocation = state.storageLocation,
            entryDate = state.entryDate,
            expiryDate = parsedExpiry,
            purchasePrice = parsedPrice,
            notes = state.notes,
            isOpened = state.isOpened,
            openedDate = parsedOpenedDate,
            openedExpiryDate = parsedOpenedExpiry,
            customLocation = state.customLocation
        )

        if (!validationResult.isValid) {
            _uiState.update { it.copy(validationErrors = validationResult) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val now = System.currentTimeMillis()
            val qty = parsedQty ?: 0.0

            if (state.isEditMode) {
                val foodItem = FoodItem(
                    id = state.foodId,
                    name = state.name.trim(),
                    category = state.category,
                    initialQuantity = if (state.initialQuantity > 0.0) state.initialQuantity else qty,
                    quantity = qty,
                    unit = state.unit,
                    storageLocation = state.storageLocation,
                    customLocation = if (state.storageLocation == StorageLocation.OTHER) state.customLocation.trim().ifBlank { null } else null,
                    entryDate = state.entryDate,
                    expiryDate = parsedExpiry,
                    isOpened = state.isOpened,
                    openedDate = parsedOpenedDate,
                    openedExpiryDate = parsedOpenedExpiry,
                    purchasePrice = parsedPrice,
                    allocatedPrice = state.allocatedPrice,
                    notes = state.notes.trim().ifBlank { null },
                    isArchived = false,
                    updatedAt = now
                )
                foodRepository.updateFood(foodItem)
            } else {
                val foodItem = FoodItem(
                    name = state.name.trim(),
                    category = state.category,
                    initialQuantity = qty,
                    quantity = qty,
                    unit = state.unit,
                    storageLocation = state.storageLocation,
                    customLocation = if (state.storageLocation == StorageLocation.OTHER) state.customLocation.trim().ifBlank { null } else null,
                    entryDate = state.entryDate,
                    expiryDate = parsedExpiry,
                    isOpened = state.isOpened,
                    openedDate = parsedOpenedDate,
                    openedExpiryDate = parsedOpenedExpiry,
                    purchasePrice = parsedPrice,
                    allocatedPrice = 0L,
                    notes = state.notes.trim().ifBlank { null },
                    isArchived = false,
                    createdAt = now,
                    updatedAt = now
                )
                foodRepository.insertFood(foodItem)
            }

            _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
            onSuccess()
        }
    }
}
