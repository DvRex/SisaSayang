package com.sisasayang.app.ui.inventory

import com.sisasayang.app.data.repository.FakeFoodActionDao
import com.sisasayang.app.data.repository.FakeFoodDao
import com.sisasayang.app.data.repository.FoodRepositoryImpl
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.StorageLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FoodDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeFoodDao: FakeFoodDao
    private lateinit var fakeActionDao: FakeFoodActionDao
    private lateinit var repository: FoodRepositoryImpl
    private lateinit var viewModel: FoodDetailViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeFoodDao = FakeFoodDao()
        fakeActionDao = FakeFoodActionDao()
        repository = FoodRepositoryImpl(
            foodDao = fakeFoodDao,
            foodActionDao = fakeActionDao
        )
        viewModel = FoodDetailViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun createAndInsertFood(
        name: String = "Telur Ayam",
        initialQty: Double = 4.0,
        quantity: Double = 4.0,
        unit: FoodUnit = FoodUnit.BUTIR,
        purchasePrice: Long? = 12_000L,
        allocatedPrice: Long = 0L,
        isArchived: Boolean = false
    ): Long {
        val food = FoodItem(
            name = name,
            category = FoodCategory.FRESH_PROTEIN,
            initialQuantity = initialQty,
            quantity = quantity,
            unit = unit,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L,
            purchasePrice = purchasePrice,
            allocatedPrice = allocatedPrice,
            isArchived = isArchived
        )
        return repository.insertFood(food)
    }

    @Test
    fun `loadFood updates uiState with requested food item`() = runTest(testDispatcher) {
        val foodId = createAndInsertFood(name = "Susu UHT", quantity = 1.0)
        viewModel.loadFood(foodId)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.foodItem)
        assertEquals("Susu UHT", state.foodItem?.name)
        assertFalse(state.isLoading)
    }

    @Test
    fun `recordFoodAction with partial quantity succeeds, logs action, and leaves item active`() = runTest(testDispatcher) {
        val foodId = createAndInsertFood(name = "Telur Ayam", initialQty = 4.0, quantity = 4.0, purchasePrice = 12_000L)
        viewModel.loadFood(foodId)
        advanceUntilIdle()

        var callbackArchived: Boolean? = null
        viewModel.recordFoodAction(
            actionType = FoodActionType.CONSUMED,
            quantity = 2.0,
            notes = "Bikin telur dadar",
            onSuccess = { isArchived -> callbackArchived = isArchived }
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmittingAction)
        assertNotNull(state.actionSuccessMessage)
        assertTrue(state.actionSuccessMessage?.contains("dikonsumsi") == true)
        assertTrue(state.actionSuccessMessage?.contains("2 butir") == true)
        assertFalse(state.isArchivedAfterAction)
        assertEquals(false, callbackArchived)

        // Verify action was logged in DAO
        assertEquals(1, fakeActionDao.actions.size)
        val action = fakeActionDao.actions.first()
        assertEquals("Telur Ayam", action.foodName)
        assertEquals(FoodActionType.CONSUMED.name, action.actionType)
        assertEquals(2.0, action.quantity, 0.001)
        assertEquals(6_000L, action.financialValue) // 2/4 * 12_000 = 6_000
    }

    @Test
    fun `recordFoodAction with full depletion marks isArchivedAfterAction as true`() = runTest(testDispatcher) {
        val foodId = createAndInsertFood(name = "Roti Tawar", initialQty = 1.0, quantity = 1.0, unit = FoodUnit.BUNGKUS, purchasePrice = 15_000L)
        viewModel.loadFood(foodId)
        advanceUntilIdle()

        var callbackArchived: Boolean? = null
        viewModel.recordFoodAction(
            actionType = FoodActionType.WASTED,
            quantity = 1.0,
            notes = "Sudah berjamur",
            onSuccess = { isArchived -> callbackArchived = isArchived }
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmittingAction)
        assertNotNull(state.actionSuccessMessage)
        assertTrue(state.actionSuccessMessage?.contains("dibuang") == true)
        assertTrue(state.isArchivedAfterAction)
        assertEquals(true, callbackArchived)

        // Verify action logged
        assertEquals(1, fakeActionDao.actions.size)
        val action = fakeActionDao.actions.first()
        assertEquals(15_000L, action.financialValue)
    }

    @Test
    fun `recordFoodAction with excess quantity fails and sets actionErrorMessage`() = runTest(testDispatcher) {
        val foodId = createAndInsertFood(name = "Keju", initialQty = 1.0, quantity = 1.0, unit = FoodUnit.BUNGKUS)
        viewModel.loadFood(foodId)
        advanceUntilIdle()

        var callbackInvoked = false
        viewModel.recordFoodAction(
            actionType = FoodActionType.CONSUMED,
            quantity = 5.0, // Exceeds stock 1.0
            onSuccess = { callbackInvoked = true }
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmittingAction)
        assertFalse(callbackInvoked)
        assertNotNull(state.actionErrorMessage)
        assertNull(state.actionSuccessMessage)
    }

    @Test
    fun `clearActionFeedback resets both success and error messages`() = runTest(testDispatcher) {
        val foodId = createAndInsertFood(name = "Apel", quantity = 1.0)
        viewModel.loadFood(foodId)
        advanceUntilIdle()

        viewModel.recordFoodAction(
            actionType = FoodActionType.CONSUMED,
            quantity = 1.0
        )
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.actionSuccessMessage)

        viewModel.clearActionFeedback()
        assertNull(viewModel.uiState.value.actionSuccessMessage)
        assertNull(viewModel.uiState.value.actionErrorMessage)
    }

    @Test
    fun `deleteFood calls repository and executes onSuccess callback`() = runTest(testDispatcher) {
        val foodId = createAndInsertFood(name = "Tomat", quantity = 3.0)
        var callbackInvoked = false

        viewModel.deleteFood(foodId) {
            callbackInvoked = true
        }
        advanceUntilIdle()

        assertTrue(callbackInvoked)
        assertTrue(viewModel.uiState.value.isDeleted)
        assertNull(fakeFoodDao.getFoodById(foodId))
    }

    @Test
    fun `calculateEstimatedValue computes accurate values for various pricing semantics`() {
        val standardFood = FoodItem(
            id = 1L,
            name = "Ayam",
            category = FoodCategory.FRESH_PROTEIN,
            initialQuantity = 2.0,
            quantity = 2.0,
            unit = FoodUnit.KG,
            storageLocation = StorageLocation.FREEZER,
            entryDate = 1000L,
            purchasePrice = 80_000L,
            allocatedPrice = 0L
        )

        // 1. Partial action: 1.0 out of 2.0 -> 40_000
        val partialValue = FoodDetailViewModel.calculateEstimatedValue(standardFood, 1.0)
        assertEquals(40_000L, partialValue)

        // 2. Full depletion: 2.0 out of 2.0 -> 80_000
        val fullValue = FoodDetailViewModel.calculateEstimatedValue(standardFood, 2.0)
        assertEquals(80_000L, fullValue)

        // 3. Unpriced item (null) -> null
        val unpricedFood = standardFood.copy(purchasePrice = null)
        assertNull(FoodDetailViewModel.calculateEstimatedValue(unpricedFood, 1.0))

        // 4. Free item (0L) -> 0L
        val freeFood = standardFood.copy(purchasePrice = 0L)
        assertEquals(0L, FoodDetailViewModel.calculateEstimatedValue(freeFood, 1.0))

        // 5. Zero or negative action quantity -> 0L
        assertEquals(0L, FoodDetailViewModel.calculateEstimatedValue(standardFood, 0.0))

        // 6. Remaining remainder allocation rule (preventing drift)
        // If 80_000 total, 50_000 already allocated, remaining max is 30_000
        val partiallyAllocatedFood = standardFood.copy(quantity = 1.0, allocatedPrice = 50_000L)
        val remainderValue = FoodDetailViewModel.calculateEstimatedValue(partiallyAllocatedFood, 1.0)
        assertEquals(30_000L, remainderValue)
    }
}
