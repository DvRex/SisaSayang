package com.sisasayang.app.data.repository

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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RecipeExecutionTest {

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

    private suspend fun createTestFood(
        name: String,
        initialQty: Double,
        quantity: Double,
        unit: FoodUnit = FoodUnit.BUAH,
        purchasePrice: Long? = 10_000L,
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
            entryDate = System.currentTimeMillis() - 86400000L,
            purchasePrice = purchasePrice,
            allocatedPrice = allocatedPrice,
            isArchived = isArchived
        )
        return repository.insertFood(food)
    }

    @Test
    fun `executeRecipeRescue - successful multi-ingredient deduction updates inventory and records RESCUED actions`() = runTest {
        // Setup 3 ingredients
        val nasiId = createTestFood(name = "Nasi Putih", initialQty = 2.0, quantity = 2.0, unit = FoodUnit.PORSI, purchasePrice = 6_000L)
        val telurId = createTestFood(name = "Telur Ayam", initialQty = 4.0, quantity = 4.0, unit = FoodUnit.BUTIR, purchasePrice = 12_000L)
        val bawangId = createTestFood(name = "Bawang Merah", initialQty = 10.0, quantity = 10.0, unit = FoodUnit.BUAH, purchasePrice = 5_000L)

        val deductions = listOf(
            RecipeExecutionDeduction(foodId = nasiId, quantity = 1.0),
            RecipeExecutionDeduction(foodId = telurId, quantity = 2.0),
            RecipeExecutionDeduction(foodId = bawangId, quantity = 3.0)
        )

        val result = repository.executeRecipeRescue(
            recipeName = "Nasi Goreng Penyelamat",
            deductions = deductions
        )

        assertTrue(result is RecipeExecutionResult.Success)
        val success = result as RecipeExecutionResult.Success

        assertEquals("Nasi Goreng Penyelamat", success.recipeName)
        assertEquals(3, success.executedActions.size)
        assertEquals(3, success.updatedFoods.size)

        // Financial values:
        // Nasi: (1 / 2) * 6_000 = 3_000
        // Telur: (2 / 4) * 12_000 = 6_000
        // Bawang: (3 / 10) * 5_000 = 1_500
        // Total saved: 3_000 + 6_000 + 1_500 = 10_500
        assertEquals(10_500L, success.totalSavedValue)

        // Check updated foods
        val updatedNasi = success.updatedFoods.first { it.id == nasiId }
        assertEquals(1.0, updatedNasi.quantity, 0.0001)
        assertFalse(updatedNasi.isArchived)
        assertEquals(3_000L, updatedNasi.allocatedPrice)

        val updatedTelur = success.updatedFoods.first { it.id == telurId }
        assertEquals(2.0, updatedTelur.quantity, 0.0001)
        assertFalse(updatedTelur.isArchived)
        assertEquals(6_000L, updatedTelur.allocatedPrice)

        val updatedBawang = success.updatedFoods.first { it.id == bawangId }
        assertEquals(7.0, updatedBawang.quantity, 0.0001)
        assertFalse(updatedBawang.isArchived)
        assertEquals(1_500L, updatedBawang.allocatedPrice)

        // Check actions in DAO
        assertEquals(3, fakeActionDao.actions.size)
        assertTrue(fakeActionDao.actions.all { it.actionType == FoodActionType.RESCUED.name })
        assertTrue(fakeActionDao.actions.all { it.notes == "Resep: Nasi Goreng Penyelamat" })
    }

    @Test
    fun `executeRecipeRescue - full depletion sets quantity to 0 and archives food`() = runTest {
        val telurId = createTestFood(name = "Telur Ayam", initialQty = 2.0, quantity = 2.0, unit = FoodUnit.BUTIR, purchasePrice = 6_000L)
        val bayamId = createTestFood(name = "Bayam", initialQty = 1.0, quantity = 1.0, unit = FoodUnit.IKAT, purchasePrice = 3_000L)

        val deductions = listOf(
            RecipeExecutionDeduction(foodId = telurId, quantity = 2.0),
            RecipeExecutionDeduction(foodId = bayamId, quantity = 1.0)
        )

        val result = repository.executeRecipeRescue("Omelet Sayur Kos", deductions)
        assertTrue(result is RecipeExecutionResult.Success)
        val success = result as RecipeExecutionResult.Success

        val updatedTelur = success.updatedFoods.first { it.id == telurId }
        assertEquals(0.0, updatedTelur.quantity, 0.0001)
        assertTrue(updatedTelur.isArchived)

        val updatedBayam = success.updatedFoods.first { it.id == bayamId }
        assertEquals(0.0, updatedBayam.quantity, 0.0001)
        assertTrue(updatedBayam.isArchived)

        // Active foods in repository should be empty
        val active = repository.getActiveFoods().first()
        assertTrue(active.none { it.id == telurId || it.id == bayamId })
    }

    @Test
    fun `executeRecipeRescue - rollback on insufficient stock for any ingredient preserves all original quantities and records no actions`() = runTest {
        val nasiId = createTestFood(name = "Nasi Putih", initialQty = 2.0, quantity = 2.0, unit = FoodUnit.PORSI)
        val telurId = createTestFood(name = "Telur Ayam", initialQty = 1.0, quantity = 1.0, unit = FoodUnit.BUTIR) // Only 1 available

        val deductions = listOf(
            RecipeExecutionDeduction(foodId = nasiId, quantity = 1.0),
            RecipeExecutionDeduction(foodId = telurId, quantity = 2.0) // Requesting 2! Exceeds stock
        )

        val result = repository.executeRecipeRescue("Nasi Goreng Penyelamat", deductions)
        assertTrue(result is RecipeExecutionResult.Failure.InvalidQuantity)
        val failure = result as RecipeExecutionResult.Failure.InvalidQuantity
        assertEquals("Telur Ayam", failure.foodName)

        // Verify that NO state was mutated at all
        val nasi = repository.getFoodByIdSync(nasiId)
        val telur = repository.getFoodByIdSync(telurId)
        assertEquals(2.0, nasi?.quantity ?: 0.0, 0.0001)
        assertEquals(1.0, telur?.quantity ?: 0.0, 0.0001)
        assertEquals(0, fakeActionDao.actions.size)
    }

    @Test
    fun `executeRecipeRescue - rollback on food not found preserves inventory`() = runTest {
        val nasiId = createTestFood(name = "Nasi Putih", initialQty = 2.0, quantity = 2.0)

        val deductions = listOf(
            RecipeExecutionDeduction(foodId = nasiId, quantity = 1.0),
            RecipeExecutionDeduction(foodId = 9999L, quantity = 1.0)
        )

        val result = repository.executeRecipeRescue("Nasi Goreng Penyelamat", deductions)
        assertTrue(result is RecipeExecutionResult.Failure.FoodNotFound)
        assertEquals(9999L, (result as RecipeExecutionResult.Failure.FoodNotFound).foodId)

        val nasi = repository.getFoodByIdSync(nasiId)
        assertEquals(2.0, nasi?.quantity ?: 0.0, 0.0001)
        assertEquals(0, fakeActionDao.actions.size)
    }

    @Test
    fun `executeRecipeRescue - rollback on already archived food`() = runTest {
        val nasiId = createTestFood(name = "Nasi Putih", initialQty = 2.0, quantity = 2.0)
        val telurId = createTestFood(name = "Telur Ayam", initialQty = 2.0, quantity = 0.0, isArchived = true)

        val deductions = listOf(
            RecipeExecutionDeduction(foodId = nasiId, quantity = 1.0),
            RecipeExecutionDeduction(foodId = telurId, quantity = 1.0)
        )

        val result = repository.executeRecipeRescue("Nasi Goreng Penyelamat", deductions)
        assertTrue(result is RecipeExecutionResult.Failure.FoodAlreadyArchived)

        val nasi = repository.getFoodByIdSync(nasiId)
        assertEquals(2.0, nasi?.quantity ?: 0.0, 0.0001)
        assertEquals(0, fakeActionDao.actions.size)
    }

    @Test
    fun `executeRecipeRescue - fails with EmptyDeductions when list is empty`() = runTest {
        val result = repository.executeRecipeRescue("Nasi Goreng Penyelamat", emptyList())
        assertTrue(result is RecipeExecutionResult.Failure.EmptyDeductions)
        assertEquals(0, fakeActionDao.actions.size)
    }

    @Test
    fun `executeRecipeRescue - rollback on invalid quantity zero or negative`() = runTest {
        val nasiId = createTestFood(name = "Nasi Putih", initialQty = 2.0, quantity = 2.0)

        val result = repository.executeRecipeRescue(
            "Nasi Goreng Penyelamat",
            listOf(RecipeExecutionDeduction(foodId = nasiId, quantity = 0.0))
        )
        assertTrue(result is RecipeExecutionResult.Failure.InvalidQuantity)

        val nasi = repository.getFoodByIdSync(nasiId)
        assertEquals(2.0, nasi?.quantity ?: 0.0, 0.0001)
        assertEquals(0, fakeActionDao.actions.size)
    }

    @Test
    fun `executeRecipeRescue - transactional rollback on database error restores original state`() = runTest {
        val transactionalRepository = FoodRepositoryImpl(
            foodDao = fakeFoodDao,
            foodActionDao = fakeActionDao,
            transactionRunner = { block ->
                val foodSnapshot = fakeFoodDao.foods.map { it.copy() }
                val actionSnapshot = fakeActionDao.actions.map { it.copy() }
                try {
                    block()
                } catch (t: Throwable) {
                    fakeFoodDao.foods.clear()
                    fakeFoodDao.foods.addAll(foodSnapshot)
                    fakeActionDao.actions.clear()
                    fakeActionDao.actions.addAll(actionSnapshot)
                    throw t
                }
            }
        )

        val foodId = createTestFood(name = "Ayam Potong", initialQty = 2.0, quantity = 2.0, purchasePrice = 20_000L)
        fakeActionDao.shouldFailOnInsert = true

        val result = transactionalRepository.executeRecipeRescue(
            "Ayam Goreng Penyelamat",
            listOf(RecipeExecutionDeduction(foodId = foodId, quantity = 1.0))
        )

        assertTrue(result is RecipeExecutionResult.Failure.DatabaseError)

        val food = fakeFoodDao.getFoodById(foodId)
        assertNotNull(food)
        assertEquals(2.0, food!!.quantity, 0.0001)
        assertEquals(0, fakeActionDao.actions.size)
    }
}
