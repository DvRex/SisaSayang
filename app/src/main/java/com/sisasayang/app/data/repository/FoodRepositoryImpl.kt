package com.sisasayang.app.data.repository

import androidx.room.RoomDatabase
import androidx.room.withTransaction
import com.sisasayang.app.data.local.dao.CustomStorageLocationDao
import com.sisasayang.app.data.local.dao.FoodActionDao
import com.sisasayang.app.data.local.dao.FoodDao
import com.sisasayang.app.data.local.entity.CustomStorageLocationEntity
import com.sisasayang.app.data.local.entity.FoodActionEntity
import com.sisasayang.app.data.local.entity.toDomain
import com.sisasayang.app.data.local.entity.toEntity
import com.sisasayang.app.domain.model.FoodAction
import com.sisasayang.app.domain.model.FoodActionResult
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.RecipeExecutionDeduction
import com.sisasayang.app.domain.model.RecipeExecutionResult
import com.sisasayang.app.domain.model.StorageLocation
import com.sisasayang.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlin.math.round

class FoodRepositoryImpl(
    private val foodDao: FoodDao,
    private val customStorageLocationDao: CustomStorageLocationDao? = null,
    private val foodActionDao: FoodActionDao? = null,
    private val database: RoomDatabase? = null,
    private val transactionRunner: (suspend (suspend () -> Any?) -> Any?)? = null
) : FoodRepository {

    private suspend fun <T> runInTransaction(block: suspend () -> T): T {
        return when {
            transactionRunner != null -> {
                @Suppress("UNCHECKED_CAST")
                transactionRunner.invoke { block() } as T
            }
            database != null -> {
                database.withTransaction { block() }
            }
            else -> {
                block()
            }
        }
    }

    override fun getActiveFoods(): Flow<List<FoodItem>> {
        return foodDao.getActiveFoodsFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getActiveFoodsByLocation(location: StorageLocation): Flow<List<FoodItem>> {
        return foodDao.getActiveFoodsByLocationFlow(location.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getActiveFoodsByCustomLocation(customLocation: String): Flow<List<FoodItem>> {
        return foodDao.getActiveFoodsByCustomLocationFlow(customLocation).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getFoodById(id: Long): Flow<FoodItem?> {
        return foodDao.getFoodByIdFlow(id).map { it?.toDomain() }
    }

    override suspend fun getFoodByIdSync(id: Long): FoodItem? {
        return foodDao.getFoodById(id)?.toDomain()
    }

    override suspend fun insertFood(food: FoodItem): Long {
        if (food.storageLocation == StorageLocation.OTHER && !food.customLocation.isNullOrBlank()) {
            saveCustomLocation(food.customLocation)
        }
        return foodDao.insertFood(food.toEntity())
    }

    override suspend fun updateFood(food: FoodItem) {
        if (food.storageLocation == StorageLocation.OTHER && !food.customLocation.isNullOrBlank()) {
            saveCustomLocation(food.customLocation)
        }
        foodDao.updateFood(food.toEntity())
    }

    override suspend fun deleteFood(id: Long) {
        runInTransaction {
            foodDao.deleteFoodById(id)
            foodActionDao?.deleteActionsByFoodId(id)
        }
    }

    override fun getAllCustomLocations(): Flow<List<String>> {
        val customDaoFlow = customStorageLocationDao?.getAllLocationNamesFlow() ?: flowOf(emptyList())
        val foodDistinctFlow = foodDao.getDistinctUsedCustomLocationsFlow()

        return combine(customDaoFlow, foodDistinctFlow) { fromDb, fromFoods ->
            (fromDb + fromFoods)
                .map { normalizeLocation(it) }
                .filter { it.isNotBlank() }
                .distinctBy { it.lowercase() }
                .sortedWith(String.CASE_INSENSITIVE_ORDER)
        }
    }

    override suspend fun saveCustomLocation(name: String) {
        val normalized = normalizeLocation(name)
        if (normalized.isBlank()) return

        // Skip if matches a standard built-in location
        val isStandard = StorageLocation.entries
            .filter { it != StorageLocation.OTHER }
            .any { it.displayName.equals(normalized, ignoreCase = true) }
        if (isStandard) return

        if (customStorageLocationDao != null) {
            val existing = customStorageLocationDao.findByName(normalized)
            if (existing == null) {
                customStorageLocationDao.insert(CustomStorageLocationEntity(name = normalized))
            }
        }
    }

    override fun getAllActions(): Flow<List<FoodAction>> {
        return (foodActionDao?.getAllActionsFlow() ?: flowOf(emptyList())).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getActionsByType(actionType: FoodActionType): Flow<List<FoodAction>> {
        return (foodActionDao?.getActionsByTypeFlow(actionType.name) ?: flowOf(emptyList())).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getActionsByFoodId(foodId: Long): Flow<List<FoodAction>> {
        return (foodActionDao?.getActionsByFoodIdFlow(foodId) ?: flowOf(emptyList())).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun recordAction(
        foodId: Long,
        actionType: FoodActionType,
        quantity: Double,
        notes: String?,
        timestamp: Long
    ): FoodActionResult {
        // 1. Quantity validation: must be strictly positive
        if (quantity <= 0.0) {
            return FoodActionResult.Failure.InvalidQuantity(
                requestedQuantity = quantity,
                availableQuantity = 0.0,
                reason = "Jumlah aksi harus lebih besar dari 0"
            )
        }

        // 2. Fetch target food item from local database
        val foodEntity = foodDao.getFoodById(foodId)
            ?: return FoodActionResult.Failure.FoodNotFound(foodId)

        // 3. Reject action if item is already archived or depleted
        if (foodEntity.isArchived || foodEntity.quantity <= 0.0) {
            return FoodActionResult.Failure.FoodAlreadyArchived(foodId)
        }

        // 4. Quantity validation: must not exceed available stock
        val availableQty = foodEntity.quantity
        if (quantity > availableQty + 0.00001) {
            return FoodActionResult.Failure.InvalidQuantity(
                requestedQuantity = quantity,
                availableQuantity = availableQty,
                reason = "Jumlah aksi ($quantity) melebihi stok yang tersedia ($availableQty)"
            )
        }

        // 5. Determine remaining quantity and whether depleted
        val rawRemaining = availableQty - quantity
        val isDepleted = rawRemaining <= 0.00001
        val newQuantity = if (isDepleted) 0.0 else rawRemaining

        // 6. Calculate financial value according to PRD BR-02, BR-03, BR-04, BR-11
        val purchasePrice = foodEntity.purchasePrice
        val currentAllocated = foodEntity.allocatedPrice
        val financialValue: Long? = if (purchasePrice != null) {
            if (purchasePrice == 0L) {
                0L
            } else {
                val maxAvailable = maxOf(0L, purchasePrice - currentAllocated)
                if (isDepleted) {
                    // Final depletion takes the exact remaining unallocated price to guarantee total == purchasePrice
                    maxAvailable
                } else {
                    val effectiveInitialQty = maxOf(foodEntity.initialQuantity, foodEntity.quantity)
                    val proportion = if (effectiveInitialQty > 0.0) {
                        quantity / effectiveInitialQty
                    } else {
                        1.0
                    }
                    val rawVal = proportion * purchasePrice
                    val roundedVal = round(rawVal).toLong()
                    minOf(roundedVal, maxAvailable)
                }
            }
        } else {
            null
        }

        val newAllocated = if (financialValue != null) {
            currentAllocated + financialValue
        } else {
            currentAllocated
        }

        val actionEntity = FoodActionEntity(
            foodId = foodEntity.id,
            foodName = foodEntity.name,
            actionType = actionType.name,
            quantity = quantity,
            unit = foodEntity.unit,
            financialValue = financialValue,
            notes = notes?.trim()?.ifBlank { null },
            timestamp = timestamp
        )

        val updatedFoodEntity = foodEntity.copy(
            quantity = newQuantity,
            allocatedPrice = newAllocated,
            isArchived = isDepleted,
            updatedAt = timestamp
        )

        return try {
            runInTransaction {
                val actionId = foodActionDao?.insertAction(actionEntity) ?: 0L
                foodDao.updateFood(updatedFoodEntity)
                FoodActionResult.Success(
                    action = actionEntity.copy(id = actionId).toDomain(),
                    updatedFood = updatedFoodEntity.toDomain()
                )
            }
        } catch (e: Exception) {
            FoodActionResult.Failure.DatabaseError(e)
        }
    }

    override suspend fun executeRecipeRescue(
        recipeName: String,
        deductions: List<RecipeExecutionDeduction>,
        timestamp: Long
    ): RecipeExecutionResult {
        if (deductions.isEmpty()) {
            return RecipeExecutionResult.Failure.EmptyDeductions()
        }

        return try {
            runInTransaction {
                val actionsToInsert = mutableListOf<FoodActionEntity>()
                val foodsToUpdate = mutableListOf<com.sisasayang.app.data.local.entity.FoodEntity>()
                var totalSavedPrice = 0L

                // 1. First Pass: Validate every deduction before performing any state modification
                for (deduction in deductions) {
                    if (deduction.quantity <= 0.0) {
                        return@runInTransaction RecipeExecutionResult.Failure.InvalidQuantity(
                            foodName = "Bahan #${deduction.foodId}",
                            requestedQuantity = deduction.quantity,
                            availableQuantity = 0.0,
                            reason = "Jumlah bahan yang digunakan harus lebih besar dari 0"
                        )
                    }

                    val foodEntity = foodDao.getFoodById(deduction.foodId)
                        ?: return@runInTransaction RecipeExecutionResult.Failure.FoodNotFound(deduction.foodId)

                    if (foodEntity.isArchived || foodEntity.quantity <= 0.0) {
                        return@runInTransaction RecipeExecutionResult.Failure.FoodAlreadyArchived(
                            foodId = foodEntity.id,
                            foodName = foodEntity.name
                        )
                    }

                    val availableQty = foodEntity.quantity
                    if (deduction.quantity > availableQty + 0.00001) {
                        return@runInTransaction RecipeExecutionResult.Failure.InvalidQuantity(
                            foodName = foodEntity.name,
                            requestedQuantity = deduction.quantity,
                            availableQuantity = availableQty,
                            reason = "Stok '${foodEntity.name}' tidak mencukupi (dibutuhkan ${deduction.quantity}, tersedia $availableQty)"
                        )
                    }

                    val rawRemaining = availableQty - deduction.quantity
                    val isDepleted = rawRemaining <= 0.00001
                    val newQuantity = if (isDepleted) 0.0 else rawRemaining

                    // Calculate proportional financial value (BR-02, BR-03, BR-04, BR-11)
                    val purchasePrice = foodEntity.purchasePrice
                    val currentAllocated = foodEntity.allocatedPrice
                    val financialValue: Long? = if (purchasePrice != null) {
                        if (purchasePrice == 0L) {
                            0L
                        } else {
                            val maxAvailable = maxOf(0L, purchasePrice - currentAllocated)
                            if (isDepleted) {
                                maxAvailable
                            } else {
                                val effectiveInitialQty = maxOf(foodEntity.initialQuantity, foodEntity.quantity)
                                val proportion = if (effectiveInitialQty > 0.0) {
                                    deduction.quantity / effectiveInitialQty
                                } else {
                                    1.0
                                }
                                val rawVal = proportion * purchasePrice
                                val roundedVal = round(rawVal).toLong()
                                minOf(roundedVal, maxAvailable)
                            }
                        }
                    } else {
                        null
                    }

                    if (financialValue != null) {
                        totalSavedPrice += financialValue
                    }

                    val newAllocated = if (financialValue != null) {
                        currentAllocated + financialValue
                    } else {
                        currentAllocated
                    }

                    val actionEntity = FoodActionEntity(
                        foodId = foodEntity.id,
                        foodName = foodEntity.name,
                        actionType = FoodActionType.RESCUED.name,
                        quantity = deduction.quantity,
                        unit = foodEntity.unit,
                        financialValue = financialValue,
                        notes = "Resep: $recipeName",
                        timestamp = timestamp
                    )

                    val updatedFoodEntity = foodEntity.copy(
                        quantity = newQuantity,
                        allocatedPrice = newAllocated,
                        isArchived = isDepleted,
                        updatedAt = timestamp
                    )

                    actionsToInsert.add(actionEntity)
                    foodsToUpdate.add(updatedFoodEntity)
                }

                // 2. Second Pass: Persist all updates atomically
                val insertedActions = actionsToInsert.map { action ->
                    val actionId = foodActionDao?.insertAction(action) ?: 0L
                    action.copy(id = actionId).toDomain()
                }

                foodsToUpdate.forEach { food ->
                    foodDao.updateFood(food)
                }

                RecipeExecutionResult.Success(
                    recipeName = recipeName,
                    executedActions = insertedActions,
                    updatedFoods = foodsToUpdate.map { it.toDomain() },
                    totalSavedValue = totalSavedPrice
                )
            }
        } catch (e: Exception) {
            RecipeExecutionResult.Failure.DatabaseError(e)
        }
    }

    private fun normalizeLocation(raw: String): String {
        return raw.trim().replace("\\s+".toRegex(), " ")
    }
}
