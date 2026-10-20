package com.sisasayang.app.ui.history

import com.sisasayang.app.data.local.dao.FoodActionDao
import com.sisasayang.app.data.local.dao.FoodDao
import com.sisasayang.app.data.local.entity.FoodActionEntity
import com.sisasayang.app.data.local.entity.FoodEntity
import com.sisasayang.app.data.repository.FoodRepositoryImpl
import com.sisasayang.app.domain.model.FoodActionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class HistoryTestFoodDao : FoodDao {
    override fun getActiveFoodsFlow(): Flow<List<FoodEntity>> = flowOf(emptyList())
    override fun getActiveFoodsByLocationFlow(location: String): Flow<List<FoodEntity>> = flowOf(emptyList())
    override fun getActiveFoodsByCustomLocationFlow(customLocation: String): Flow<List<FoodEntity>> = flowOf(emptyList())
    override fun getDistinctUsedCustomLocationsFlow(): Flow<List<String>> = flowOf(emptyList())
    override suspend fun getFoodById(id: Long): FoodEntity? = null
    override fun getFoodByIdFlow(id: Long): Flow<FoodEntity?> = flowOf(null)
    override suspend fun insertFood(food: FoodEntity): Long = 1L
    override suspend fun updateFood(food: FoodEntity): Int = 1
    override suspend fun deleteFood(food: FoodEntity): Int = 1
    override suspend fun deleteFoodById(id: Long): Int = 1
    override suspend fun archiveFood(id: Long, updatedAt: Long): Int = 1
    override fun getArchivedFoodsFlow(): Flow<List<FoodEntity>> = flowOf(emptyList())
}

private class HistoryTestFoodActionDao : FoodActionDao {
    private val actionList = mutableListOf<FoodActionEntity>()
    val actionsFlow = MutableStateFlow<List<FoodActionEntity>>(emptyList())
    private var nextId = 1L

    fun seedActions(newActions: List<FoodActionEntity>) {
        actionList.clear()
        actionList.addAll(newActions)
        actionsFlow.value = actionList.sortedByDescending { it.timestamp }
    }

    override fun getAllActionsFlow(): Flow<List<FoodActionEntity>> = actionsFlow

    override fun getActionsByTypeFlow(actionType: String): Flow<List<FoodActionEntity>> {
        return flowOf(actionList.filter { it.actionType == actionType }.sortedByDescending { it.timestamp })
    }

    override fun getActionsByFoodIdFlow(foodId: Long): Flow<List<FoodActionEntity>> {
        return flowOf(actionList.filter { it.foodId == foodId }.sortedByDescending { it.timestamp })
    }

    override suspend fun getActionById(id: Long): FoodActionEntity? = actionList.find { it.id == id }

    override suspend fun insertAction(action: FoodActionEntity): Long {
        val id = if (action.id == 0L) nextId++ else action.id
        val entity = action.copy(id = id)
        actionList.add(entity)
        actionsFlow.value = actionList.sortedByDescending { it.timestamp }
        return id
    }

    override suspend fun deleteActionById(id: Long): Int {
        val removed = actionList.removeIf { it.id == id }
        if (removed) actionsFlow.value = actionList.sortedByDescending { it.timestamp }
        return if (removed) 1 else 0
    }

    override suspend fun deleteActionsByFoodId(foodId: Long): Int {
        val count = actionList.count { it.foodId == foodId }
        actionList.removeIf { it.foodId == foodId }
        if (count > 0) actionsFlow.value = actionList.sortedByDescending { it.timestamp }
        return count
    }

    override suspend fun clearAllActions(): Int {
        val count = actionList.size
        actionList.clear()
        actionsFlow.value = emptyList()
        return count
    }

    override fun getTotalFinancialValueByTypeFlow(actionType: String): Flow<Long?> {
        val matching = actionList.filter { it.actionType == actionType && it.financialValue != null }
        return flowOf(if (matching.isNotEmpty()) matching.sumOf { it.financialValue ?: 0L } else null)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeActionDao: HistoryTestFoodActionDao
    private lateinit var repository: FoodRepositoryImpl
    private lateinit var viewModel: HistoryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeActionDao = HistoryTestFoodActionDao()
        repository = FoodRepositoryImpl(
            foodDao = HistoryTestFoodDao(),
            foodActionDao = fakeActionDao
        )
        viewModel = HistoryViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state returns empty list and zeroed summary when no actions exist`() = runTest(testDispatcher) {
        advanceUntilIdle()

        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(0, state.allActions.size)
        assertEquals(0, state.filteredActions.size)
        assertEquals(0L, state.summary.totalSavedRupiah)
        assertEquals(0L, state.summary.totalWastedRupiah)
        assertEquals(0, state.summary.savedCount)
        assertEquals(0, state.summary.wastedCount)
        assertEquals(0, state.summary.totalActionCount)
        assertNull(state.summary.transparencyNote)
    }

    @Test
    fun `summary accurately computes saved and wasted rupiah and counts`() = runTest(testDispatcher) {
        val actions = listOf(
            FoodActionEntity(
                id = 1L,
                foodId = 10L,
                foodName = "Bayam",
                actionType = FoodActionType.CONSUMED.name,
                quantity = 1.0,
                unit = "ikat",
                financialValue = 15_000L,
                timestamp = 1000L
            ),
            FoodActionEntity(
                id = 2L,
                foodId = 11L,
                foodName = "Daging Ayam",
                actionType = FoodActionType.DONATED.name,
                quantity = 0.5,
                unit = "kg",
                financialValue = 10_000L,
                timestamp = 2000L
            ),
            FoodActionEntity(
                id = 3L,
                foodId = 12L,
                foodName = "Telur",
                actionType = FoodActionType.RESCUED.name,
                quantity = 2.0,
                unit = "butir",
                financialValue = 5_000L,
                timestamp = 3000L
            ),
            FoodActionEntity(
                id = 4L,
                foodId = 13L,
                foodName = "Roti Basi",
                actionType = FoodActionType.WASTED.name,
                quantity = 1.0,
                unit = "bungkus",
                financialValue = 8_000L,
                timestamp = 4000L
            )
        )
        fakeActionDao.seedActions(actions)
        advanceUntilIdle()

        val state = viewModel.uiState.first { state -> state.allActions.size == 4 }
        // Saved: CONSUMED (15k) + DONATED (10k) + RESCUED (5k) = 30k
        assertEquals(30_000L, state.summary.totalSavedRupiah)
        // Wasted: WASTED (8k)
        assertEquals(8_000L, state.summary.totalWastedRupiah)
        assertEquals(3, state.summary.savedCount)
        assertEquals(1, state.summary.wastedCount)
        assertEquals(4, state.summary.totalActionCount)
        assertEquals(4, state.summary.pricedActionCount)
        assertEquals(0, state.summary.unpricedActionCount)
        assertNull(state.summary.transparencyNote)
        assertTrue(state.summary.formattedSavedRupiah.contains("30"))
        assertTrue(state.summary.formattedWastedRupiah.contains("8"))
    }

    @Test
    fun `unpriced items are excluded from financial sums and trigger transparency note`() = runTest(testDispatcher) {
        val actions = listOf(
            FoodActionEntity(
                id = 1L,
                foodId = 10L,
                foodName = "Bayam Kebun Sendiri",
                actionType = FoodActionType.CONSUMED.name,
                quantity = 2.0,
                unit = "ikat",
                financialValue = null,
                timestamp = 1000L
            ),
            FoodActionEntity(
                id = 2L,
                foodId = 11L,
                foodName = "Daging Sapi",
                actionType = FoodActionType.CONSUMED.name,
                quantity = 0.5,
                unit = "kg",
                financialValue = 25_000L,
                timestamp = 2000L
            ),
            FoodActionEntity(
                id = 3L,
                foodId = 12L,
                foodName = "Sayur Basi",
                actionType = FoodActionType.WASTED.name,
                quantity = 1.0,
                unit = "porsi",
                financialValue = null,
                timestamp = 3000L
            )
        )
        fakeActionDao.seedActions(actions)
        advanceUntilIdle()

        val state = viewModel.uiState.first { state -> state.allActions.size == 3 }
        assertEquals(25_000L, state.summary.totalSavedRupiah)
        assertEquals(0L, state.summary.totalWastedRupiah)
        assertEquals(1, state.summary.pricedActionCount)
        assertEquals(2, state.summary.unpricedActionCount)
        assertEquals(3, state.summary.totalActionCount)
        assertNotNull(state.summary.transparencyNote)
        assertEquals("Dihitung dari 1 dari 3 aksi yang memiliki catatan harga.", state.summary.transparencyNote)
    }

    @Test
    fun `filtering by action types correctly updates filteredActions list`() = runTest(testDispatcher) {
        val actions = listOf(
            FoodActionEntity(id = 1L, foodId = 1L, foodName = "A", actionType = FoodActionType.CONSUMED.name, quantity = 1.0, unit = "pcs", timestamp = 100L),
            FoodActionEntity(id = 2L, foodId = 2L, foodName = "B", actionType = FoodActionType.WASTED.name, quantity = 1.0, unit = "pcs", timestamp = 200L),
            FoodActionEntity(id = 3L, foodId = 3L, foodName = "C", actionType = FoodActionType.DONATED.name, quantity = 1.0, unit = "pcs", timestamp = 300L),
            FoodActionEntity(id = 4L, foodId = 4L, foodName = "D", actionType = FoodActionType.RESCUED.name, quantity = 1.0, unit = "pcs", timestamp = 400L)
        )
        fakeActionDao.seedActions(actions)
        advanceUntilIdle()

        // Filter ALL
        var state = viewModel.uiState.first { it.allActions.size == 4 }
        assertEquals(4, state.filteredActions.size)

        // Filter CONSUMED
        viewModel.selectFilter(HistoryFilterType.CONSUMED)
        advanceUntilIdle()
        state = viewModel.uiState.first { it.selectedFilter == HistoryFilterType.CONSUMED }
        assertEquals(1, state.filteredActions.size)
        assertEquals(FoodActionType.CONSUMED, state.filteredActions.first().actionType)

        // Filter WASTED
        viewModel.selectFilter(HistoryFilterType.WASTED)
        advanceUntilIdle()
        state = viewModel.uiState.first { it.selectedFilter == HistoryFilterType.WASTED }
        assertEquals(1, state.filteredActions.size)
        assertEquals(FoodActionType.WASTED, state.filteredActions.first().actionType)

        // Filter DONATED
        viewModel.selectFilter(HistoryFilterType.DONATED)
        advanceUntilIdle()
        state = viewModel.uiState.first { it.selectedFilter == HistoryFilterType.DONATED }
        assertEquals(1, state.filteredActions.size)
        assertEquals(FoodActionType.DONATED, state.filteredActions.first().actionType)

        // Filter RESCUED
        viewModel.selectFilter(HistoryFilterType.RESCUED)
        advanceUntilIdle()
        state = viewModel.uiState.first { it.selectedFilter == HistoryFilterType.RESCUED }
        assertEquals(1, state.filteredActions.size)
        assertEquals(FoodActionType.RESCUED, state.filteredActions.first().actionType)

        // Back to ALL
        viewModel.selectFilter(HistoryFilterType.ALL)
        advanceUntilIdle()
        state = viewModel.uiState.first { it.selectedFilter == HistoryFilterType.ALL }
        assertEquals(4, state.filteredActions.size)
    }

    @Test
    fun `free items with 0L financial value are counted as priced and do not trigger transparency note`() = runTest(testDispatcher) {
        val actions = listOf(
            FoodActionEntity(
                id = 1L,
                foodId = 1L,
                foodName = "Bantuan Pangan Gratis",
                actionType = FoodActionType.CONSUMED.name,
                quantity = 1.0,
                unit = "paket",
                financialValue = 0L,
                timestamp = 100L
            )
        )
        fakeActionDao.seedActions(actions)
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.allActions.size == 1 }
        assertEquals(0L, state.summary.totalSavedRupiah)
        assertEquals(1, state.summary.pricedActionCount)
        assertEquals(0, state.summary.unpricedActionCount)
        assertNull(state.summary.transparencyNote)
    }

    @Test
    fun `regression - Donasi appears as Didonasikan and filtering by Donasi excludes consumption records`() = runTest(testDispatcher) {
        val actions = listOf(
            FoodActionEntity(
                id = 1L,
                foodId = 101L,
                foodName = "Indomie Goreng",
                actionType = FoodActionType.DONATED.name,
                quantity = 1.0,
                unit = "bungkus",
                financialValue = 3_500L,
                timestamp = 2000L
            ),
            FoodActionEntity(
                id = 2L,
                foodId = 101L,
                foodName = "Indomie Goreng",
                actionType = FoodActionType.CONSUMED.name,
                quantity = 1.0,
                unit = "bungkus",
                financialValue = 3_500L,
                timestamp = 1000L
            )
        )
        fakeActionDao.seedActions(actions)
        advanceUntilIdle()

        // 1. Initial state has both actions
        var state = viewModel.uiState.first { it.allActions.size == 2 }
        assertEquals(2, state.filteredActions.size)

        // Verify domain mappings and display names
        val donatedAction = state.allActions.first { it.id == 1L }
        val consumedAction = state.allActions.first { it.id == 2L }
        assertEquals(FoodActionType.DONATED, donatedAction.actionType)
        assertEquals("Didonasikan", donatedAction.actionType.displayName)
        assertEquals(FoodActionType.CONSUMED, consumedAction.actionType)
        assertEquals("Dikonsumsi", consumedAction.actionType.displayName)

        // 2. Select DONATED filter
        viewModel.selectFilter(HistoryFilterType.DONATED)
        advanceUntilIdle()
        state = viewModel.uiState.first { it.selectedFilter == HistoryFilterType.DONATED }

        // Must contain only DONATED, absolutely no CONSUMED records
        assertEquals(1, state.filteredActions.size)
        assertEquals(1L, state.filteredActions.first().id)
        assertEquals(FoodActionType.DONATED, state.filteredActions.first().actionType)
        assertEquals("Didonasikan", state.filteredActions.first().actionType.displayName)
        assertTrue(state.filteredActions.none { it.actionType == FoodActionType.CONSUMED })

        // 3. Select CONSUMED filter
        viewModel.selectFilter(HistoryFilterType.CONSUMED)
        advanceUntilIdle()
        state = viewModel.uiState.first { it.selectedFilter == HistoryFilterType.CONSUMED }

        assertEquals(1, state.filteredActions.size)
        assertEquals(2L, state.filteredActions.first().id)
        assertEquals(FoodActionType.CONSUMED, state.filteredActions.first().actionType)
        assertEquals("Dikonsumsi", state.filteredActions.first().actionType.displayName)
        assertTrue(state.filteredActions.none { it.actionType == FoodActionType.DONATED })
    }
}
