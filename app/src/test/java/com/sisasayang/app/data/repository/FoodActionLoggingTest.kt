package com.sisasayang.app.data.repository

import com.sisasayang.app.data.local.dao.FoodActionDao
import com.sisasayang.app.data.local.entity.FoodActionEntity
import com.sisasayang.app.data.local.entity.FoodEntity
import com.sisasayang.app.domain.model.FoodActionResult
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.StorageLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeFoodActionDao : FoodActionDao {
    val actions = mutableListOf<FoodActionEntity>()
    private var nextId = 1L
    var shouldFailOnInsert = false

    override fun getAllActionsFlow(): Flow<List<FoodActionEntity>> {
        return flowOf(actions.sortedByDescending { it.timestamp })
    }

    override fun getActionsByTypeFlow(actionType: String): Flow<List<FoodActionEntity>> {
        return flowOf(actions.filter { it.actionType == actionType }.sortedByDescending { it.timestamp })
    }

    override fun getActionsByFoodIdFlow(foodId: Long): Flow<List<FoodActionEntity>> {
        return flowOf(actions.filter { it.foodId == foodId }.sortedByDescending { it.timestamp })
    }

    override suspend fun getActionById(id: Long): FoodActionEntity? {
        return actions.find { it.id == id }
    }

    override suspend fun insertAction(action: FoodActionEntity): Long {
        if (shouldFailOnInsert) {
            throw IllegalStateException("Simulated database failure during action insert")
        }
        val id = if (action.id == 0L) nextId++ else action.id
        val entity = action.copy(id = id)
        actions.add(entity)
        return id
    }

    override suspend fun deleteActionById(id: Long): Int {
        return if (actions.removeIf { it.id == id }) 1 else 0
    }

    override suspend fun deleteActionsByFoodId(foodId: Long): Int {
        val initialSize = actions.size
        actions.removeIf { it.foodId == foodId }
        return initialSize - actions.size
    }

    override suspend fun clearAllActions(): Int {
        val count = actions.size
        actions.clear()
        return count
    }

    override fun getTotalFinancialValueByTypeFlow(actionType: String): Flow<Long?> {
        val matching = actions.filter { it.actionType == actionType && it.financialValue != null }
        return flowOf(if (matching.isNotEmpty()) matching.sumOf { it.financialValue ?: 0L } else null)
    }
}

class FoodActionLoggingTest {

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
        name: String = "Telur Ayam",
        initialQty: Double = 4.0,
        quantity: Double = 4.0,
        unit: FoodUnit = FoodUnit.BUTIR,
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
    fun `recordAction - partial consumption reduces quantity and logs action`() = runTest {
        val foodId = createTestFood(initialQty = 4.0, quantity = 4.0, purchasePrice = 20_000L)

        val result = repository.recordConsumption(
            foodId = foodId,
            quantity = 1.0,
            notes = "Dibuat telur ceplok sarapan"
        )

        assertTrue(result is FoodActionResult.Success)
        val success = result as FoodActionResult.Success

        // Verify action log details
        assertEquals(FoodActionType.CONSUMED, success.action.actionType)
        assertEquals(1.0, success.action.quantity, 0.0001)
        assertEquals(FoodUnit.BUTIR, success.action.unit)
        assertEquals("Telur Ayam", success.action.foodName)
        assertEquals(5_000L, success.action.financialValue) // (1 / 4) * 20_000 = 5_000
        assertEquals("Dibuat telur ceplok sarapan", success.action.notes)

        // Verify inventory update
        assertEquals(3.0, success.updatedFood.quantity, 0.0001)
        assertFalse(success.updatedFood.isArchived)
        assertEquals(5_000L, success.updatedFood.allocatedPrice)

        // Verify state in DAO
        val persisted = fakeFoodDao.getFoodById(foodId)
        assertNotNull(persisted)
        assertEquals(3.0, persisted!!.quantity, 0.0001)
        assertFalse(persisted.isArchived)
        assertEquals(1, fakeActionDao.actions.size)
    }

    @Test
    fun `recordAction - full consumption sets quantity to 0 and archives food`() = runTest {
        val foodId = createTestFood(initialQty = 2.0, quantity = 2.0, purchasePrice = 12_000L)

        val result = repository.recordConsumption(
            foodId = foodId,
            quantity = 2.0,
            notes = "Habis dimakan bareng teman kos"
        )

        assertTrue(result is FoodActionResult.Success)
        val success = result as FoodActionResult.Success

        assertEquals(0.0, success.updatedFood.quantity, 0.0001)
        assertTrue(success.updatedFood.isArchived)
        assertEquals(12_000L, success.action.financialValue)

        // Active foods list should no longer include this food
        val activeFoods = repository.getActiveFoods().first()
        assertFalse(activeFoods.any { it.id == foodId })
    }

    @Test
    fun `recordAction - partial and full waste logging`() = runTest {
        val foodId = createTestFood(name = "Tempe Goreng", initialQty = 4.0, quantity = 4.0, purchasePrice = 8_000L)

        // 1. Partial waste of 1 piece
        val wasteResult1 = repository.recordWaste(
            foodId = foodId,
            quantity = 1.0,
            notes = "1 potong sudah berlendir"
        )
        assertTrue(wasteResult1 is FoodActionResult.Success)
        val success1 = wasteResult1 as FoodActionResult.Success
        assertEquals(FoodActionType.WASTED, success1.action.actionType)
        assertEquals(2_000L, success1.action.financialValue)
        assertEquals(3.0, success1.updatedFood.quantity, 0.0001)
        assertFalse(success1.updatedFood.isArchived)

        // 2. Full waste of remaining 3 pieces
        val wasteResult2 = repository.recordWaste(
            foodId = foodId,
            quantity = 3.0,
            notes = "Sisa 3 potong basi berjamur"
        )
        assertTrue(wasteResult2 is FoodActionResult.Success)
        val success2 = wasteResult2 as FoodActionResult.Success
        assertEquals(FoodActionType.WASTED, success2.action.actionType)
        assertEquals(6_000L, success2.action.financialValue)
        assertEquals(0.0, success2.updatedFood.quantity, 0.0001)
        assertTrue(success2.updatedFood.isArchived)

        // Total wasted = 2_000 + 6_000 = 8_000 (matches initial price exactly)
        assertEquals(2, fakeActionDao.actions.size)
        val totalWasteValue = fakeActionDao.actions.sumOf { it.financialValue ?: 0L }
        assertEquals(8_000L, totalWasteValue)
    }

    @Test
    fun `recordAction - donation logging`() = runTest {
        val foodId = createTestFood(name = "Pisang Cavendish", initialQty = 6.0, quantity = 6.0, unit = FoodUnit.BUAH, purchasePrice = 18_000L)

        val result = repository.recordDonation(
            foodId = foodId,
            quantity = 2.0,
            notes = "Diberikan ke tetangga kamar kos"
        )

        assertTrue(result is FoodActionResult.Success)
        val success = result as FoodActionResult.Success
        assertEquals(FoodActionType.DONATED, success.action.actionType)
        assertEquals(6_000L, success.action.financialValue)
        assertEquals(4.0, success.updatedFood.quantity, 0.0001)
        assertFalse(success.updatedFood.isArchived)
    }

    @Test
    fun `recordAction - recipe rescue logging`() = runTest {
        val foodId = createTestFood(name = "Nasi Putih Sisa", initialQty = 2.0, quantity = 2.0, unit = FoodUnit.PORSI, purchasePrice = 6_000L)

        val result = repository.recordRescue(
            foodId = foodId,
            quantity = 1.0,
            notes = "Dipakai masak Nasi Goreng Penyelamat"
        )

        assertTrue(result is FoodActionResult.Success)
        val success = result as FoodActionResult.Success
        assertEquals(FoodActionType.RESCUED, success.action.actionType)
        assertEquals(3_000L, success.action.financialValue)
        assertEquals(1.0, success.updatedFood.quantity, 0.0001)
    }

    @Test
    fun `recordAction - fails with InvalidQuantity when quantity is zero or negative`() = runTest {
        val foodId = createTestFood(quantity = 5.0)

        val zeroResult = repository.recordConsumption(foodId = foodId, quantity = 0.0)
        assertTrue(zeroResult is FoodActionResult.Failure.InvalidQuantity)

        val negResult = repository.recordConsumption(foodId = foodId, quantity = -2.0)
        assertTrue(negResult is FoodActionResult.Failure.InvalidQuantity)

        // Inventory must remain completely unchanged
        val food = repository.getFoodByIdSync(foodId)
        assertEquals(5.0, food?.quantity ?: 0.0, 0.0001)
        assertEquals(0, fakeActionDao.actions.size)
    }

    @Test
    fun `recordAction - fails with InvalidQuantity when quantity exceeds available stock`() = runTest {
        val foodId = createTestFood(quantity = 2.0)

        val result = repository.recordConsumption(foodId = foodId, quantity = 2.5)
        assertTrue(result is FoodActionResult.Failure.InvalidQuantity)

        val failure = result as FoodActionResult.Failure.InvalidQuantity
        assertEquals(2.5, failure.requestedQuantity, 0.0001)
        assertEquals(2.0, failure.availableQuantity, 0.0001)

        val food = repository.getFoodByIdSync(foodId)
        assertEquals(2.0, food?.quantity ?: 0.0, 0.0001)
        assertEquals(0, fakeActionDao.actions.size)
    }

    @Test
    fun `recordAction - fails with FoodNotFound when food id does not exist`() = runTest {
        val result = repository.recordConsumption(foodId = 99999L, quantity = 1.0)
        assertTrue(result is FoodActionResult.Failure.FoodNotFound)
        assertEquals(99999L, (result as FoodActionResult.Failure.FoodNotFound).foodId)
    }

    @Test
    fun `recordAction - fails with FoodAlreadyArchived when food is archived`() = runTest {
        val foodId = createTestFood(quantity = 0.0, isArchived = true)

        val result = repository.recordConsumption(foodId = foodId, quantity = 1.0)
        assertTrue(result is FoodActionResult.Failure.FoodAlreadyArchived)
    }

    @Test
    fun `recordAction - calculates proportional financial value and rounds correctly without exceeding total price`() = runTest {
        // 3 units for Rp 10.000 -> 10.000 / 3 = 3333.333...
        val foodId = createTestFood(name = "Kecap Manis", initialQty = 3.0, quantity = 3.0, purchasePrice = 10_000L)

        // Action 1: 1 unit -> round(3333.33) = 3333
        val res1 = repository.recordConsumption(foodId, 1.0) as FoodActionResult.Success
        assertEquals(3_333L, res1.action.financialValue)
        assertEquals(3_333L, res1.updatedFood.allocatedPrice)

        // Action 2: 1 unit -> round(3333.33) = 3333
        val res2 = repository.recordConsumption(foodId, 1.0) as FoodActionResult.Success
        assertEquals(3_333L, res2.action.financialValue)
        assertEquals(6_666L, res2.updatedFood.allocatedPrice)

        // Action 3: Final remaining 1 unit -> takes remaining 10.000 - 6.666 = 3334
        val res3 = repository.recordConsumption(foodId, 1.0) as FoodActionResult.Success
        assertEquals(3_334L, res3.action.financialValue)
        assertEquals(10_000L, res3.updatedFood.allocatedPrice)
        assertTrue(res3.updatedFood.isArchived)

        // Sum of all 3 actions MUST match purchasePrice exactly (PRD BR-11: no drift, no double counting)
        val total = res1.action.financialValue!! + res2.action.financialValue!! + res3.action.financialValue!!
        assertEquals(10_000L, total)
    }

    @Test
    fun `recordAction - item without purchase price logs null financial value`() = runTest {
        val foodId = createTestFood(name = "Cabai Rawit", initialQty = 10.0, quantity = 10.0, purchasePrice = null)

        val result = repository.recordConsumption(foodId, 5.0) as FoodActionResult.Success
        assertNull(result.action.financialValue)
        assertEquals(5.0, result.updatedFood.quantity, 0.0001)
    }

    @Test
    fun `recordAction - free item with purchasePrice 0 logs 0 financial value`() = runTest {
        val foodId = createTestFood(name = "Kue dari Teman", initialQty = 2.0, quantity = 2.0, purchasePrice = 0L)

        val result = repository.recordConsumption(foodId, 1.0) as FoodActionResult.Success
        assertEquals(0L, result.action.financialValue)
    }

    @Test
    fun `recordAction - consistency when transaction fails rolls back changes`() = runTest {
        // Setup repository with simulated transactional rollback runner
        val transactionalRepository = FoodRepositoryImpl(
            foodDao = fakeFoodDao,
            foodActionDao = fakeActionDao,
            transactionRunner = { block ->
                val foodSnapshot = fakeFoodDao.foods.map { it.copy() }
                val actionSnapshot = fakeActionDao.actions.map { it.copy() }
                try {
                    block()
                } catch (t: Throwable) {
                    // Rollback
                    fakeFoodDao.foods.clear()
                    fakeFoodDao.foods.addAll(foodSnapshot)
                    fakeActionDao.actions.clear()
                    fakeActionDao.actions.addAll(actionSnapshot)
                    throw t
                }
            }
        )

        val foodId = createTestFood(name = "Apel Fuji", initialQty = 5.0, quantity = 5.0, purchasePrice = 25_000L)
        fakeActionDao.shouldFailOnInsert = true

        val result = transactionalRepository.recordConsumption(foodId, 2.0)
        assertTrue(result is FoodActionResult.Failure.DatabaseError)

        // Assert both food quantity and action log were rolled back cleanly
        val food = fakeFoodDao.getFoodById(foodId)
        assertNotNull(food)
        assertEquals(5.0, food!!.quantity, 0.0001)
        assertEquals(0, fakeActionDao.actions.size)
    }

    @Test
    fun `deleteFood - deletes food and associated action logs`() = runTest {
        val foodId = createTestFood(name = "Susu UHT", initialQty = 2.0, quantity = 2.0, purchasePrice = 18_000L)

        // Log an action
        val actionRes = repository.recordConsumption(foodId, 1.0)
        assertTrue(actionRes.isSuccess)
        assertEquals(1, fakeActionDao.actions.size)

        // Delete food permanently
        repository.deleteFood(foodId)

        // Both food and action logs must be removed
        assertNull(fakeFoodDao.getFoodById(foodId))
        val actions = repository.getActionsByFoodId(foodId).first()
        assertTrue(actions.isEmpty())
    }

    @Test
    fun `getAllActions and getActionsByType - flows return actions in descending order`() = runTest {
        val foodId = createTestFood(name = "Wortel", initialQty = 10.0, quantity = 10.0, purchasePrice = 10_000L)

        repository.recordAction(foodId, FoodActionType.CONSUMED, 2.0, timestamp = 1000L)
        repository.recordAction(foodId, FoodActionType.WASTED, 1.0, timestamp = 2000L)
        repository.recordAction(foodId, FoodActionType.DONATED, 3.0, timestamp = 3000L)

        val allActions = repository.getAllActions().first()
        assertEquals(3, allActions.size)
        // Ordered by timestamp desc
        assertEquals(3000L, allActions[0].timestamp)
        assertEquals(2000L, allActions[1].timestamp)
        assertEquals(1000L, allActions[2].timestamp)

        val wastedActions = repository.getActionsByType(FoodActionType.WASTED).first()
        assertEquals(1, wastedActions.size)
        assertEquals(FoodActionType.WASTED, wastedActions[0].actionType)

        val consumedActions = repository.getActionsByType(FoodActionType.CONSUMED).first()
        assertEquals(1, consumedActions.size)
        assertEquals(FoodActionType.CONSUMED, consumedActions[0].actionType)
    }

    @Test
    fun `regression - Konsumsi persists as CONSUMED, Buang as WASTED, Donasi as DONATED with correct displayNames and type filtering`() = runTest {
        val foodId = createTestFood(name = "Indomie Goreng", initialQty = 5.0, quantity = 5.0, unit = FoodUnit.BUNGKUS, purchasePrice = 15_000L)

        // 1. Record Konsumsi
        val consumeResult = repository.recordAction(foodId, FoodActionType.CONSUMED, 1.0, timestamp = 1000L)
        assertTrue(consumeResult is FoodActionResult.Success)
        val consumeAction = (consumeResult as FoodActionResult.Success).action
        assertEquals(FoodActionType.CONSUMED, consumeAction.actionType)
        assertEquals("CONSUMED", fakeActionDao.actions.find { it.id == consumeAction.id }?.actionType)
        assertEquals("Dikonsumsi", consumeAction.actionType.displayName)

        // 2. Record Buang
        val wasteResult = repository.recordAction(foodId, FoodActionType.WASTED, 1.0, timestamp = 2000L)
        assertTrue(wasteResult is FoodActionResult.Success)
        val wasteAction = (wasteResult as FoodActionResult.Success).action
        assertEquals(FoodActionType.WASTED, wasteAction.actionType)
        assertEquals("WASTED", fakeActionDao.actions.find { it.id == wasteAction.id }?.actionType)
        assertEquals("Dibuang", wasteAction.actionType.displayName)

        // 3. Record Donasi
        val donateResult = repository.recordAction(foodId, FoodActionType.DONATED, 1.0, timestamp = 3000L)
        assertTrue(donateResult is FoodActionResult.Success)
        val donateAction = (donateResult as FoodActionResult.Success).action
        assertEquals(FoodActionType.DONATED, donateAction.actionType)
        assertEquals("DONATED", fakeActionDao.actions.find { it.id == donateAction.id }?.actionType)
        assertEquals("Didonasikan", donateAction.actionType.displayName)

        // 4. Verify getActionsByType filtering
        val donatedList = repository.getActionsByType(FoodActionType.DONATED).first()
        assertEquals(1, donatedList.size)
        assertEquals(FoodActionType.DONATED, donatedList.first().actionType)
        assertEquals("Didonasikan", donatedList.first().actionType.displayName)
        assertEquals("Indomie Goreng", donatedList.first().foodName)
        // Ensure no consumption records in donatedList
        assertTrue(donatedList.none { it.actionType == FoodActionType.CONSUMED })

        // 5. Verify string synonym parsing resilience (never fall back to CONSUMED for Donasi/Buang)
        assertEquals(FoodActionType.DONATED, FoodActionType.fromString("DONATED"))
        assertEquals(FoodActionType.DONATED, FoodActionType.fromString("DONASI"))
        assertEquals(FoodActionType.DONATED, FoodActionType.fromString("donasi"))
        assertEquals(FoodActionType.DONATED, FoodActionType.fromString("Didonasikan"))
        assertEquals(FoodActionType.WASTED, FoodActionType.fromString("WASTED"))
        assertEquals(FoodActionType.WASTED, FoodActionType.fromString("BUANG"))
        assertEquals(FoodActionType.WASTED, FoodActionType.fromString("buang"))
        assertEquals(FoodActionType.WASTED, FoodActionType.fromString("Dibuang"))
        assertEquals(FoodActionType.CONSUMED, FoodActionType.fromString("CONSUMED"))
        assertEquals(FoodActionType.CONSUMED, FoodActionType.fromString("KONSUMSI"))
        assertEquals(FoodActionType.CONSUMED, FoodActionType.fromString("Dikonsumsi"))
    }
}
