package com.sisasayang.app.ui.inventory

import com.sisasayang.app.data.repository.FakeFoodDao
import com.sisasayang.app.data.repository.FoodRepositoryImpl
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddEditFoodViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeFoodDao: FakeFoodDao
    private lateinit var repository: FoodRepositoryImpl
    private lateinit var viewModel: AddEditFoodViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeFoodDao = FakeFoodDao()
        repository = FoodRepositoryImpl(fakeFoodDao)
        viewModel = AddEditFoodViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `saveFood - saves opened package date and custom location correctly`() = runTest(testDispatcher) {
        val entryDate = 1000L
        val openedDate = 1200L
        val openedExpiry = 1800L

        viewModel.updateName("Susu Sapi Segar")
        viewModel.updateCategory(FoodCategory.DAIRY)
        viewModel.updateQuantity("1")
        viewModel.updateUnit(FoodUnit.LITER)
        viewModel.updateEntryDate(entryDate)
        viewModel.updateStorageLocation(StorageLocation.OTHER, "Kulkas Bersama Lt. 2")
        viewModel.updateIsOpened(true)
        viewModel.updateOpenedDate(openedDate)
        viewModel.updateHasOpenedExpiryDate(true)
        viewModel.updateOpenedExpiryDate(openedExpiry)
        viewModel.updateHasPurchasePrice(true)
        viewModel.updatePurchasePriceText("25000")

        var saved = false
        viewModel.saveFood {
            saved = true
        }
        advanceUntilIdle()

        assertTrue(saved)
        assertTrue(viewModel.uiState.value.saveSuccess)

        val food = fakeFoodDao.foods.first()
        assertEquals("Susu Sapi Segar", food.name)
        assertEquals(true, food.isOpened)
        assertEquals(openedDate, food.openedDate)
        assertEquals(openedExpiry, food.openedExpiryDate)
        assertEquals("OTHER", food.storageLocation)
        assertEquals("Kulkas Bersama Lt. 2", food.customLocation)
        assertEquals(25000L, food.purchasePrice)
    }

    @Test
    fun `saveFood - free price saves 0L and not null`() = runTest(testDispatcher) {
        viewModel.updateName("Pisang Tetangga")
        viewModel.updateCategory(FoodCategory.FRUITS)
        viewModel.updateQuantity("2")
        viewModel.updateUnit(FoodUnit.BUAH)
        viewModel.updateHasPurchasePrice(true)
        viewModel.updateIsFreePrice(true)

        var saved = false
        viewModel.saveFood {
            saved = true
        }
        advanceUntilIdle()

        assertTrue(saved)
        val food = fakeFoodDao.foods.first()
        assertEquals(0L, food.purchasePrice)
    }

    @Test
    fun `loadFood - populates opened date and custom location for editing`() = runTest(testDispatcher) {
        val originalItem = FoodItem(
            name = "Santan Cair",
            category = FoodCategory.STAPLE_SEASONING,
            initialQuantity = 200.0,
            quantity = 200.0,
            unit = FoodUnit.ML,
            storageLocation = StorageLocation.OTHER,
            customLocation = "Rak Bumbu Kering",
            entryDate = 1000L,
            isOpened = true,
            openedDate = 1100L,
            openedExpiryDate = 1500L,
            purchasePrice = 6000L
        )
        val id = repository.insertFood(originalItem)
        advanceUntilIdle()

        viewModel.loadFood(id)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Santan Cair", state.name)
        assertEquals(true, state.isOpened)
        assertEquals(1100L, state.openedDate)
        assertEquals(true, state.hasOpenedExpiryDate)
        assertEquals(1500L, state.openedExpiryDate)
        assertEquals(StorageLocation.OTHER, state.storageLocation)
        assertEquals("Rak Bumbu Kering", state.customLocation)
        assertEquals("6000", state.purchasePriceText)
    }
}
