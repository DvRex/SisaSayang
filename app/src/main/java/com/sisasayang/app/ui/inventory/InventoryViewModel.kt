package com.sisasayang.app.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisasayang.app.domain.model.ExpiryStatusFilter
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.InventorySortOption
import com.sisasayang.app.domain.model.StorageLocation
import com.sisasayang.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class InventoryFilterCriteria(
    val searchQuery: String = "",
    val selectedCategory: FoodCategory? = null,
    val selectedStatus: ExpiryStatusFilter = ExpiryStatusFilter.ALL,
    val selectedSort: InventorySortOption = InventorySortOption.EXPIRY_PRIORITY,
    val standardLocation: StorageLocation? = null,
    val customLocationName: String? = null
)

data class InventoryUiState(
    val foodList: List<FoodItem> = emptyList(),
    val allFoods: List<FoodItem> = emptyList(),
    val selectedLocation: StorageLocation? = null,
    val selectedCustomLocation: String? = null,
    val availableCustomLocations: List<String> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: FoodCategory? = null,
    val selectedStatus: ExpiryStatusFilter = ExpiryStatusFilter.ALL,
    val selectedSort: InventorySortOption = InventorySortOption.EXPIRY_PRIORITY,
    val isLoading: Boolean = false,
    val totalCount: Int = 0
) {
    val isFilterOrSearchActive: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedCategory != null ||
            selectedStatus != ExpiryStatusFilter.ALL ||
            selectedLocation != null ||
            !selectedCustomLocation.isNullOrBlank()

    val isSearchOnlyActive: Boolean
        get() = searchQuery.isNotBlank() &&
            selectedCategory == null &&
            selectedStatus == ExpiryStatusFilter.ALL &&
            selectedLocation == null &&
            selectedCustomLocation.isNullOrBlank()

    val isFilterOnlyActive: Boolean
        get() = searchQuery.isBlank() &&
            (selectedCategory != null ||
                selectedStatus != ExpiryStatusFilter.ALL ||
                selectedLocation != null ||
                !selectedCustomLocation.isNullOrBlank())

    val isSearchAndFilterActive: Boolean
        get() = searchQuery.isNotBlank() &&
            (selectedCategory != null ||
                selectedStatus != ExpiryStatusFilter.ALL ||
                selectedLocation != null ||
                !selectedCustomLocation.isNullOrBlank())
}

class InventoryViewModel(
    private val foodRepository: FoodRepository
) : ViewModel() {

    private val _criteria = MutableStateFlow(InventoryFilterCriteria())
    val criteria: StateFlow<InventoryFilterCriteria> = _criteria.asStateFlow()

    val selectedLocation: StateFlow<StorageLocation?> = _criteria
        .map { it.standardLocation }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), null)

    val uiState: StateFlow<InventoryUiState> = combine(
        foodRepository.getActiveFoods(),
        foodRepository.getAllCustomLocations(),
        _criteria
    ) { activeFoods, customLocations, filter ->
        val now = System.currentTimeMillis()
        val threeDaysMillis = 3 * 86_400_000L

        // 1. In-memory Filtering
        val filteredFoods = activeFoods.filter { food ->
            // A. Storage Location Filter
            val matchesLocation = when {
                filter.standardLocation == StorageLocation.OTHER && !filter.customLocationName.isNullOrBlank() -> {
                    food.storageLocation == StorageLocation.OTHER &&
                        food.customLocation.equals(filter.customLocationName, ignoreCase = true)
                }
                filter.standardLocation != null && filter.standardLocation != StorageLocation.OTHER -> {
                    food.storageLocation == filter.standardLocation
                }
                else -> true
            }

            // B. Category Filter
            val matchesCategory = filter.selectedCategory == null || food.category == filter.selectedCategory

            // C. Expiry Status Filter
            val matchesStatus = when (filter.selectedStatus) {
                ExpiryStatusFilter.ALL -> true
                ExpiryStatusFilter.EXPIRED -> {
                    food.expiryDate != null && food.expiryDate < now
                }
                ExpiryStatusFilter.EXPIRING_SOON -> {
                    food.expiryDate != null && food.expiryDate >= now && (food.expiryDate - now) <= threeDaysMillis
                }
                ExpiryStatusFilter.SAFE -> {
                    food.expiryDate != null && (food.expiryDate - now) > threeDaysMillis
                }
            }

            // D. Search Query (Case-insensitive, trimmed)
            val cleanQuery = filter.searchQuery.trim()
            val matchesSearch = if (cleanQuery.isBlank()) {
                true
            } else {
                food.name.contains(cleanQuery, ignoreCase = true)
            }

            matchesLocation && matchesCategory && matchesStatus && matchesSearch
        }

        // 2. In-memory Sorting
        val sortedFoods = when (filter.selectedSort) {
            InventorySortOption.EXPIRY_PRIORITY -> {
                // Tier 0: Expired, Tier 1: Expiring soon (<=3 days), Tier 2: Safe (>3 days), Tier 3: No expiry date (safely at bottom)
                filteredFoods.sortedWith(
                    compareBy<FoodItem> { food ->
                        when {
                            food.expiryDate == null -> 3
                            food.expiryDate < now -> 0
                            (food.expiryDate - now) <= threeDaysMillis -> 1
                            else -> 2
                        }
                    }
                    .thenBy(nullsLast()) { it.expiryDate }
                    .thenBy { it.name.lowercase() }
                    .thenBy { it.id }
                )
            }
            InventorySortOption.EXPIRY_DATE -> {
                // Earliest valid expiry date first; items without expiry dates deterministically at end
                filteredFoods.sortedWith(
                    compareBy<FoodItem, Long?>(nullsLast()) { it.expiryDate }
                        .thenBy { it.name.lowercase() }
                        .thenBy { it.id }
                )
            }
            InventorySortOption.NAME_ASC -> {
                filteredFoods.sortedWith(
                    compareBy<FoodItem> { it.name.lowercase() }
                        .thenBy { it.id }
                )
            }
            InventorySortOption.NAME_DESC -> {
                filteredFoods.sortedWith(
                    compareByDescending<FoodItem> { it.name.lowercase() }
                        .thenBy { it.id }
                )
            }
        }

        InventoryUiState(
            foodList = sortedFoods,
            allFoods = activeFoods,
            selectedLocation = filter.standardLocation,
            selectedCustomLocation = filter.customLocationName,
            availableCustomLocations = customLocations,
            searchQuery = filter.searchQuery,
            selectedCategory = filter.selectedCategory,
            selectedStatus = filter.selectedStatus,
            selectedSort = filter.selectedSort,
            isLoading = false,
            totalCount = activeFoods.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = InventoryUiState(isLoading = true)
    )

    fun setSearchQuery(query: String) {
        _criteria.value = _criteria.value.copy(searchQuery = query)
    }

    fun clearSearchQuery() {
        _criteria.value = _criteria.value.copy(searchQuery = "")
    }

    fun selectCategory(category: FoodCategory?) {
        _criteria.value = _criteria.value.copy(selectedCategory = category)
    }

    fun selectStatus(status: ExpiryStatusFilter) {
        _criteria.value = _criteria.value.copy(selectedStatus = status)
    }

    fun selectSort(sortOption: InventorySortOption) {
        _criteria.value = _criteria.value.copy(selectedSort = sortOption)
    }

    fun selectFilter(location: StorageLocation?, customLocation: String? = null) {
        _criteria.value = _criteria.value.copy(
            standardLocation = location,
            customLocationName = customLocation
        )
    }

    fun selectLocation(location: StorageLocation?) {
        selectFilter(location, null)
    }

    fun resetFilters() {
        _criteria.value = InventoryFilterCriteria(
            selectedSort = _criteria.value.selectedSort // preserve selected sort when resetting filters
        )
    }

    fun resetAll() {
        _criteria.value = InventoryFilterCriteria()
    }
}
