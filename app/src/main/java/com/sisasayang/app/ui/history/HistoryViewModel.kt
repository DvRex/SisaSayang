package com.sisasayang.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisasayang.app.domain.model.FoodAction
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.NumberFormat
import java.util.Locale

enum class HistoryFilterType(val displayName: String) {
    ALL("Semua Aksi"),
    CONSUMED("Dikonsumsi"),
    WASTED("Dibuang"),
    DONATED("Didonasikan"),
    RESCUED("Resep Penyelamat")
}

data class HistorySummary(
    val totalSavedRupiah: Long = 0L,
    val totalWastedRupiah: Long = 0L,
    val savedCount: Int = 0,
    val wastedCount: Int = 0,
    val totalActionCount: Int = 0,
    val pricedActionCount: Int = 0,
    val unpricedActionCount: Int = 0
) {
    val formattedSavedRupiah: String
        get() {
            val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
            return "Rp ${format.format(totalSavedRupiah)}"
        }

    val formattedWastedRupiah: String
        get() {
            val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
            return "Rp ${format.format(totalWastedRupiah)}"
        }

    val transparencyNote: String?
        get() = if (unpricedActionCount > 0 && totalActionCount > 0) {
            "Dihitung dari $pricedActionCount dari $totalActionCount aksi yang memiliki catatan harga."
        } else null
}

data class HistoryUiState(
    val allActions: List<FoodAction> = emptyList(),
    val filteredActions: List<FoodAction> = emptyList(),
    val selectedFilter: HistoryFilterType = HistoryFilterType.ALL,
    val summary: HistorySummary = HistorySummary(),
    val isLoading: Boolean = false
)

class HistoryViewModel(
    private val foodRepository: FoodRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(HistoryFilterType.ALL)
    val selectedFilter: StateFlow<HistoryFilterType> = _selectedFilter.asStateFlow()

    val uiState: StateFlow<HistoryUiState> = combine(
        foodRepository.getAllActions(),
        _selectedFilter
    ) { actions, filter ->
        val filtered = when (filter) {
            HistoryFilterType.ALL -> actions
            HistoryFilterType.CONSUMED -> actions.filter { it.actionType == FoodActionType.CONSUMED }
            HistoryFilterType.WASTED -> actions.filter { it.actionType == FoodActionType.WASTED }
            HistoryFilterType.DONATED -> actions.filter { it.actionType == FoodActionType.DONATED }
            HistoryFilterType.RESCUED -> actions.filter { it.actionType == FoodActionType.RESCUED }
        }

        val savedActions = actions.filter { it.actionType.isPositiveImpact }
        val wastedActions = actions.filter { it.actionType == FoodActionType.WASTED }

        val totalSavedRupiah = savedActions.mapNotNull { it.financialValue }.sum()
        val totalWastedRupiah = wastedActions.mapNotNull { it.financialValue }.sum()

        val pricedCount = actions.count { it.financialValue != null }
        val unpricedCount = actions.count { it.financialValue == null }

        HistoryUiState(
            allActions = actions,
            filteredActions = filtered,
            selectedFilter = filter,
            summary = HistorySummary(
                totalSavedRupiah = totalSavedRupiah,
                totalWastedRupiah = totalWastedRupiah,
                savedCount = savedActions.size,
                wastedCount = wastedActions.size,
                totalActionCount = actions.size,
                pricedActionCount = pricedCount,
                unpricedActionCount = unpricedCount
            ),
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HistoryUiState(isLoading = true)
    )

    fun selectFilter(filter: HistoryFilterType) {
        _selectedFilter.value = filter
    }
}
