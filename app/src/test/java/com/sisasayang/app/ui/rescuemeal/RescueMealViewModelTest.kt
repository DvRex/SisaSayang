package com.sisasayang.app.ui.rescuemeal

import com.sisasayang.app.data.repository.FakeFoodActionDao
import com.sisasayang.app.data.repository.FakeFoodDao
import com.sisasayang.app.data.repository.FoodRepositoryImpl
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.RecipeExecutionDeduction
import com.sisasayang.app.domain.model.RecipeExecutionResult
import com.sisasayang.app.domain.model.StorageLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RescueMealViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeFoodDao: FakeFoodDao
    private lateinit var fakeActionDao: FakeFoodActionDao
    private lateinit var repository: FoodRepositoryImpl
    private lateinit var viewModel: RescueMealViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeFoodDao = FakeFoodDao()
        fakeActionDao = FakeFoodActionDao()
        repository = FoodRepositoryImpl(
            foodDao = fakeFoodDao,
            foodActionDao = fakeActionDao
        )
        viewModel = RescueMealViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun insertFood(
        name: String,
        initialQty: Double,
        quantity: Double,
        unit: FoodUnit = FoodUnit.BUAH,
        purchasePrice: Long? = 10_000L
    ): Long {
        val food = FoodItem(
            name = name,
            category = FoodCategory.FRESH_PROTEIN,
            initialQuantity = initialQty,
            quantity = quantity,
            unit = unit,
            storageLocation = StorageLocation.CHILLER,
            entryDate = System.currentTimeMillis() - 86400000L,
            purchasePrice = purchasePrice
        )
        return repository.insertFood(food)
    }

    @Test
    fun `initial state is Idle`() = runTest(testDispatcher) {
        assertEquals(RecipeExecutionUiState.Idle, viewModel.executionState.value)
    }

    @Test
    fun `executeRecipe - success updates executionState to Success with correct values`() = runTest(testDispatcher) {
        val foodId = insertFood("Telur Ayam", 4.0, 4.0, FoodUnit.BUTIR, 10_000L)

        viewModel.executeRecipe(
            recipeName = "Omelet Sayur Kos",
            deductions = listOf(RecipeExecutionDeduction(foodId = foodId, quantity = 2.0))
        )

        advanceUntilIdle()

        val state = viewModel.executionState.value
        assertTrue(state is RecipeExecutionUiState.Success)
        val success = (state as RecipeExecutionUiState.Success).result
        assertEquals("Omelet Sayur Kos", success.recipeName)
        assertEquals(5_000L, success.totalSavedValue)
        assertEquals(1, success.executedActions.size)
        assertEquals(2.0, success.updatedFoods.first().quantity, 0.0001)
    }

    @Test
    fun `executeRecipe - failure on insufficient stock updates executionState to Error`() = runTest(testDispatcher) {
        val foodId = insertFood("Nasi Putih", 1.0, 1.0, FoodUnit.PORSI)

        viewModel.executeRecipe(
            recipeName = "Nasi Goreng Penyelamat",
            deductions = listOf(RecipeExecutionDeduction(foodId = foodId, quantity = 2.0)) // Exceeds stock
        )

        advanceUntilIdle()

        val state = viewModel.executionState.value
        assertTrue(state is RecipeExecutionUiState.Error)
        val error = state as RecipeExecutionUiState.Error
        assertTrue(error.message.contains("tidak mencukupi"))
    }

    @Test
    fun `executeRecipe - empty deductions immediately sets Error without executing`() = runTest(testDispatcher) {
        viewModel.executeRecipe("Resep Kosong", emptyList())

        val state = viewModel.executionState.value
        assertTrue(state is RecipeExecutionUiState.Error)
        assertEquals("Tidak ada bahan yang dipilih untuk dimasak.", (state as RecipeExecutionUiState.Error).message)
    }

    @Test
    fun `executeRecipe - rapid repeated taps are dropped due to atomic lock`() = runTest(testDispatcher) {
        val foodId = insertFood("Telur Ayam", 4.0, 4.0, FoodUnit.BUTIR, 12_000L)

        // Trigger two executions in rapid succession before advanceUntilIdle
        viewModel.executeRecipe(
            recipeName = "Omelet Sayur Kos",
            deductions = listOf(RecipeExecutionDeduction(foodId = foodId, quantity = 1.0))
        )
        // Second call while first is in-flight should be dropped by atomic lock
        viewModel.executeRecipe(
            recipeName = "Omelet Sayur Kos",
            deductions = listOf(RecipeExecutionDeduction(foodId = foodId, quantity = 1.0))
        )

        advanceUntilIdle()

        // Only 1 execution action should be saved in DAO
        assertEquals(1, fakeActionDao.actions.size)
        assertEquals(3.0, fakeFoodDao.getFoodById(foodId)?.quantity ?: 0.0, 0.0001)
    }

    @Test
    fun `dismissExecutionDialog - resets executionState to Idle`() = runTest(testDispatcher) {
        val foodId = insertFood("Telur Ayam", 4.0, 4.0)
        viewModel.executeRecipe(
            recipeName = "Omelet Sayur Kos",
            deductions = listOf(RecipeExecutionDeduction(foodId = foodId, quantity = 1.0))
        )
        advanceUntilIdle()
        assertTrue(viewModel.executionState.value is RecipeExecutionUiState.Success)

        viewModel.dismissExecutionDialog()
        assertEquals(RecipeExecutionUiState.Idle, viewModel.executionState.value)
    }
}
