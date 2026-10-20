package com.sisasayang.app.domain.repository

import com.sisasayang.app.domain.model.FoodAction
import com.sisasayang.app.domain.model.FoodActionResult
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.StorageLocation
import com.sisasayang.app.domain.model.RecipeExecutionDeduction
import com.sisasayang.app.domain.model.RecipeExecutionResult
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    fun getActiveFoods(): Flow<List<FoodItem>>
    fun getActiveFoodsByLocation(location: StorageLocation): Flow<List<FoodItem>>
    fun getActiveFoodsByCustomLocation(customLocation: String): Flow<List<FoodItem>>
    fun getFoodById(id: Long): Flow<FoodItem?>
    suspend fun getFoodByIdSync(id: Long): FoodItem?
    suspend fun insertFood(food: FoodItem): Long
    suspend fun updateFood(food: FoodItem)
    suspend fun deleteFood(id: Long)
    fun getAllCustomLocations(): Flow<List<String>>
    suspend fun saveCustomLocation(name: String)

    // Food Actions & History
    fun getAllActions(): Flow<List<FoodAction>>
    fun getActionsByType(actionType: FoodActionType): Flow<List<FoodAction>>
    fun getActionsByFoodId(foodId: Long): Flow<List<FoodAction>>
    suspend fun recordAction(
        foodId: Long,
        actionType: FoodActionType,
        quantity: Double,
        notes: String? = null,
        timestamp: Long = System.currentTimeMillis()
    ): FoodActionResult

    // Convenience action shortcuts
    suspend fun recordConsumption(
        foodId: Long,
        quantity: Double,
        notes: String? = null,
        timestamp: Long = System.currentTimeMillis()
    ): FoodActionResult = recordAction(foodId, FoodActionType.CONSUMED, quantity, notes, timestamp)

    suspend fun recordWaste(
        foodId: Long,
        quantity: Double,
        notes: String? = null,
        timestamp: Long = System.currentTimeMillis()
    ): FoodActionResult = recordAction(foodId, FoodActionType.WASTED, quantity, notes, timestamp)

    suspend fun recordDonation(
        foodId: Long,
        quantity: Double,
        notes: String? = null,
        timestamp: Long = System.currentTimeMillis()
    ): FoodActionResult = recordAction(foodId, FoodActionType.DONATED, quantity, notes, timestamp)

    suspend fun recordRescue(
        foodId: Long,
        quantity: Double,
        notes: String? = null,
        timestamp: Long = System.currentTimeMillis()
    ): FoodActionResult = recordAction(foodId, FoodActionType.RESCUED, quantity, notes, timestamp)

    // Recipe Execution (Multi-ingredient atomic transaction)
    suspend fun executeRecipeRescue(
        recipeName: String,
        deductions: List<RecipeExecutionDeduction>,
        timestamp: Long = System.currentTimeMillis()
    ): RecipeExecutionResult
}

