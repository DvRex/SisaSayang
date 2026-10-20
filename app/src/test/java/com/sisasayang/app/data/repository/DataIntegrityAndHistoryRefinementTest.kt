package com.sisasayang.app.data.repository

import com.sisasayang.app.domain.model.FoodActionResult
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.RecipeExecutionDeduction
import com.sisasayang.app.domain.model.RecipeExecutionResult
import com.sisasayang.app.domain.model.StorageLocation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Phase 8 Data Integrity and Financial Refinement Test Suite.
 * Validates PRD rules:
 * - BR-02: Nullable purchase prices excluded from monetary sums with transparency note.
 * - BR-03 & BR-04: Proportional price allocation for partial actions.
 * - BR-05: Automatic archiving on stock depletion without breaking historical action logs.
 * - BR-10 & BR-11: No double counting, integer/long Rupiah precision, final depletion absorbs rounding remainders.
 * - Atomic transactions and rollback safety.
 */
class DataIntegrityAndHistoryRefinementTest {

    private lateinit var fakeFoodDao: FakeFoodDao
    private lateinit var fakeActionDao: FakeFoodActionDao
    private lateinit var repository: FoodRepositoryImpl

    @Before
    fun setUp() {
        fakeFoodDao = FakeFoodDao()
        fakeActionDao = FakeFoodActionDao()
        repository = FoodRepositoryImpl(
            foodDao = fakeFoodDao,
            foodActionDao = fakeActionDao
        )
    }

    private suspend fun insertFood(
        name: String,
        initialQty: Double,
        quantity: Double,
        category: FoodCategory = FoodCategory.VEGETABLES,
        unit: FoodUnit = FoodUnit.BUAH,
        purchasePrice: Long? = null,
        allocatedPrice: Long = 0L,
        isArchived: Boolean = false
    ): Long {
        val food = FoodItem(
            name = name,
            category = category,
            initialQuantity = initialQty,
            quantity = quantity,
            unit = unit,
            storageLocation = StorageLocation.ROOM_TEMP,
            entryDate = 1000L,
            expiryDate = 5000L,
            purchasePrice = purchasePrice,
            allocatedPrice = allocatedPrice,
            isArchived = isArchived
        )
        return repository.insertFood(food)
    }

    @Test
    fun `financial integrity - partial deductions absorb rounding remainder on final depletion guaranteeing exact sum`() = runTest {
        // Total price = Rp 10.000 for 3 buah (10.000 / 3 = 3333.333...)
        val foodId = insertFood(
            name = "Apel Fuji",
            initialQty = 3.0,
            quantity = 3.0,
            category = FoodCategory.FRUITS,
            unit = FoodUnit.BUAH,
            purchasePrice = 10_000L
        )

        // 1. First partial consumption: 1.0 buah
        val r1 = repository.recordAction(foodId, FoodActionType.CONSUMED, 1.0, timestamp = 100L)
        assertTrue(r1 is FoodActionResult.Success)
        val s1 = r1 as FoodActionResult.Success
        assertEquals(3333L, s1.action.financialValue)
        assertEquals(2.0, s1.updatedFood.quantity, 0.0001)
        assertEquals(3333L, s1.updatedFood.allocatedPrice)
        assertFalse(s1.updatedFood.isArchived)

        // 2. Second partial waste: 1.0 buah
        val r2 = repository.recordAction(foodId, FoodActionType.WASTED, 1.0, timestamp = 200L)
        assertTrue(r2 is FoodActionResult.Success)
        val s2 = r2 as FoodActionResult.Success
        assertEquals(3333L, s2.action.financialValue)
        assertEquals(1.0, s2.updatedFood.quantity, 0.0001)
        assertEquals(6666L, s2.updatedFood.allocatedPrice)
        assertFalse(s2.updatedFood.isArchived)

        // 3. Final depletion donation: 1.0 buah
        // Must absorb remainder: 10_000 - 6666 = 3334L
        val r3 = repository.recordAction(foodId, FoodActionType.DONATED, 1.0, timestamp = 300L)
        assertTrue(r3 is FoodActionResult.Success)
        val s3 = r3 as FoodActionResult.Success
        assertEquals(3334L, s3.action.financialValue)
        assertEquals(0.0, s3.updatedFood.quantity, 0.0001)
        assertEquals(10_000L, s3.updatedFood.allocatedPrice)
        assertTrue(s3.updatedFood.isArchived)

        // Verify total sum of all 3 actions strictly equals initial purchase price
        val allActions = repository.getActionsByFoodId(foodId).first()
        val totalAllocated = allActions.mapNotNull { it.financialValue }.sum()
        assertEquals(10_000L, totalAllocated)
    }

    @Test
    fun `financial integrity - null purchase price preserves null financialValue across all action types`() = runTest {
        val foodId = insertFood(
            name = "Mangga Kebun Tetangga",
            initialQty = 4.0,
            quantity = 4.0,
            category = FoodCategory.FRUITS,
            unit = FoodUnit.BUAH,
            purchasePrice = null // No price recorded
        )

        // Consume 1
        val r1 = repository.recordAction(foodId, FoodActionType.CONSUMED, 1.0, timestamp = 100L)
        assertTrue(r1 is FoodActionResult.Success)
        assertNull((r1 as FoodActionResult.Success).action.financialValue)

        // Waste 1
        val r2 = repository.recordAction(foodId, FoodActionType.WASTED, 1.0, timestamp = 200L)
        assertTrue(r2 is FoodActionResult.Success)
        assertNull((r2 as FoodActionResult.Success).action.financialValue)

        // Donate 2 (depletion)
        val r3 = repository.recordAction(foodId, FoodActionType.DONATED, 2.0, timestamp = 300L)
        assertTrue(r3 is FoodActionResult.Success)
        val s3 = r3 as FoodActionResult.Success
        assertNull(s3.action.financialValue)
        assertEquals(0.0, s3.updatedFood.quantity, 0.0001)
        assertTrue(s3.updatedFood.isArchived)

        val actions = repository.getActionsByFoodId(foodId).first()
        assertEquals(3, actions.size)
        assertTrue(actions.all { it.financialValue == null })
    }

    @Test
    fun `financial integrity - free food (0L price) records 0L and is treated as priced`() = runTest {
        val foodId = insertFood(
            name = "Bantuan Beras",
            initialQty = 5.0,
            quantity = 5.0,
            category = FoodCategory.STAPLE_SEASONING,
            unit = FoodUnit.KG,
            purchasePrice = 0L // Explicitly Rp 0
        )

        val r = repository.recordAction(foodId, FoodActionType.CONSUMED, 2.0, timestamp = 100L)
        assertTrue(r is FoodActionResult.Success)
        val action = (r as FoodActionResult.Success).action
        assertEquals(0L, action.financialValue)
        assertEquals("Rp 0", action.formattedFinancialValue)
    }

    @Test
    fun `lifecycle integrity - depleted items are archived from active inventory but history is preserved`() = runTest {
        val foodId = insertFood(
            name = "Roti Tawar",
            initialQty = 1.0,
            quantity = 1.0,
            category = FoodCategory.PROCESSED_FOOD,
            unit = FoodUnit.BUNGKUS,
            purchasePrice = 15_000L
        )

        // Verify active before depletion
        val activeBefore = repository.getActiveFoods().first()
        assertEquals(1, activeBefore.size)
        assertEquals(foodId, activeBefore.first().id)

        // Consume all
        val result = repository.recordAction(foodId, FoodActionType.CONSUMED, 1.0, timestamp = 100L)
        assertTrue(result is FoodActionResult.Success)
        assertTrue((result as FoodActionResult.Success).updatedFood.isArchived)

        // Verify excluded from active inventory
        val activeAfter = repository.getActiveFoods().first()
        assertTrue(activeAfter.isEmpty())

        // Verify food entity still exists in DB as archived
        val dbFood = fakeFoodDao.getFoodById(foodId)
        assertNotNull(dbFood)
        assertTrue(dbFood!!.isArchived)
        assertEquals(0.0, dbFood.quantity, 0.0001)

        // Verify action history is completely intact
        val history = repository.getAllActions().first()
        assertEquals(1, history.size)
        assertEquals("Roti Tawar", history.first().foodName)
        assertEquals(15_000L, history.first().financialValue)
    }

    @Test
    fun `recipe execution - atomicity and proportional price allocation for RESCUED actions`() = runTest {
        val telurId = insertFood(
            name = "Telur Ayam",
            initialQty = 4.0,
            quantity = 4.0,
            category = FoodCategory.FRESH_PROTEIN,
            unit = FoodUnit.BUTIR,
            purchasePrice = 10_000L // 2.500 per butir
        )
        val sayurId = insertFood(
            name = "Bayam",
            initialQty = 2.0,
            quantity = 2.0,
            category = FoodCategory.VEGETABLES,
            unit = FoodUnit.IKAT,
            purchasePrice = 4_000L // 2.000 per ikat
        )

        val deductions = listOf(
            RecipeExecutionDeduction(foodId = telurId, quantity = 2.0),
            RecipeExecutionDeduction(foodId = sayurId, quantity = 1.0)
        )

        val result = repository.executeRecipeRescue("Telur Dadar Sayur", deductions, timestamp = 500L)
        assertTrue(result is RecipeExecutionResult.Success)
        val success = result as RecipeExecutionResult.Success

        // Telur: 2/4 * 10.000 = 5.000. Sayur: 1/2 * 4.000 = 2.000. Total = 7.000
        assertEquals(7_000L, success.totalSavedValue)
        assertEquals(2, success.executedActions.size)

        // Verify actions logged as RESCUED with recipe notes
        assertTrue(success.executedActions.all { it.actionType == FoodActionType.RESCUED })
        assertTrue(success.executedActions.all { it.notes == "Resep: Telur Dadar Sayur" })

        // Verify remaining stock in active inventory
        val active = repository.getActiveFoods().first()
        val updatedTelur = active.find { it.id == telurId }
        val updatedSayur = active.find { it.id == sayurId }

        assertNotNull(updatedTelur)
        assertEquals(2.0, updatedTelur!!.quantity, 0.0001)
        assertEquals(5_000L, updatedTelur.allocatedPrice)

        assertNotNull(updatedSayur)
        assertEquals(1.0, updatedSayur!!.quantity, 0.0001)
        assertEquals(2_000L, updatedSayur.allocatedPrice)
    }

    @Test
    fun `recipe execution - insufficient stock in pass 1 aborts without mutating any food`() = runTest {
        val telurId = insertFood(
            name = "Telur Ayam",
            initialQty = 4.0,
            quantity = 1.0, // Only 1 available
            category = FoodCategory.FRESH_PROTEIN,
            unit = FoodUnit.BUTIR,
            purchasePrice = 10_000L
        )
        val kecapId = insertFood(
            name = "Kecap Manis",
            initialQty = 1.0,
            quantity = 1.0,
            category = FoodCategory.STAPLE_SEASONING,
            unit = FoodUnit.BUNGKUS,
            purchasePrice = 5_000L
        )

        val deductions = listOf(
            RecipeExecutionDeduction(foodId = telurId, quantity = 2.0), // Needs 2, fails!
            RecipeExecutionDeduction(foodId = kecapId, quantity = 0.5)
        )

        val result = repository.executeRecipeRescue("Nasi Goreng", deductions)
        assertTrue(result is RecipeExecutionResult.Failure.InvalidQuantity)

        // Verify NO changes were made to ANY food item
        val telurAfter = fakeFoodDao.getFoodById(telurId)!!
        val kecapAfter = fakeFoodDao.getFoodById(kecapId)!!
        assertEquals(1.0, telurAfter.quantity, 0.0001)
        assertEquals(0L, telurAfter.allocatedPrice)
        assertEquals(1.0, kecapAfter.quantity, 0.0001)
        assertEquals(0L, kecapAfter.allocatedPrice)

        // Verify NO actions were logged
        val actions = repository.getAllActions().first()
        assertTrue(actions.isEmpty())
    }

    @Test
    fun `negative stock prevention - exceeding quantity is rejected`() = runTest {
        val foodId = insertFood(
            name = "Tahu",
            initialQty = 2.0,
            quantity = 2.0,
            category = FoodCategory.FRESH_PROTEIN,
            unit = FoodUnit.BUAH,
            purchasePrice = 4_000L
        )

        // Try to consume 2.5
        val result = repository.recordAction(foodId, FoodActionType.CONSUMED, 2.5)
        assertTrue(result is FoodActionResult.Failure.InvalidQuantity)

        // Verify stock is untouched
        val food = fakeFoodDao.getFoodById(foodId)!!
        assertEquals(2.0, food.quantity, 0.0001)
        assertEquals(0L, food.allocatedPrice)
        assertFalse(food.isArchived)

        // Verify no action inserted
        val actions = repository.getAllActions().first()
        assertTrue(actions.isEmpty())
    }

    @Test
    fun `archived item protection - cannot perform action on already archived food`() = runTest {
        val foodId = insertFood(
            name = "Tempe Basi",
            initialQty = 1.0,
            quantity = 0.0,
            category = FoodCategory.FRESH_PROTEIN,
            unit = FoodUnit.BUAH,
            purchasePrice = 3_000L,
            isArchived = true
        )

        val result = repository.recordAction(foodId, FoodActionType.WASTED, 0.5)
        assertTrue(result is FoodActionResult.Failure.FoodAlreadyArchived)
    }

    @Test
    fun `transaction failure rollback - simulated database error leaves database in original state`() = runTest {
        val foodId = insertFood(
            name = "Susu UHT",
            initialQty = 1.0,
            quantity = 1.0,
            category = FoodCategory.DAIRY,
            unit = FoodUnit.LITER,
            purchasePrice = 18_000L
        )

        // Simulate failure on action insertion
        fakeActionDao.shouldFailOnInsert = true

        val result = repository.recordAction(foodId, FoodActionType.CONSUMED, 0.5)
        assertTrue(result is FoodActionResult.Failure.DatabaseError)

        // Verify food quantity was NOT decremented in DB due to transaction safety
        val food = fakeFoodDao.getFoodById(foodId)!!
        assertEquals(1.0, food.quantity, 0.0001)
        assertEquals(0L, food.allocatedPrice)
        assertFalse(food.isArchived)
    }
}
