package com.sisasayang.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sisasayang.app.data.local.entity.FoodActionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodActionDao {

    @Query("SELECT * FROM food_actions ORDER BY timestamp DESC, id DESC")
    fun getAllActionsFlow(): Flow<List<FoodActionEntity>>

    @Query("SELECT * FROM food_actions WHERE action_type = :actionType ORDER BY timestamp DESC, id DESC")
    fun getActionsByTypeFlow(actionType: String): Flow<List<FoodActionEntity>>

    @Query("SELECT * FROM food_actions WHERE food_id = :foodId ORDER BY timestamp DESC, id DESC")
    fun getActionsByFoodIdFlow(foodId: Long): Flow<List<FoodActionEntity>>

    @Query("SELECT * FROM food_actions WHERE id = :id LIMIT 1")
    suspend fun getActionById(id: Long): FoodActionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAction(action: FoodActionEntity): Long

    @Query("DELETE FROM food_actions WHERE id = :id")
    suspend fun deleteActionById(id: Long): Int

    @Query("DELETE FROM food_actions WHERE food_id = :foodId")
    suspend fun deleteActionsByFoodId(foodId: Long): Int

    @Query("DELETE FROM food_actions")
    suspend fun clearAllActions(): Int

    @Query("SELECT SUM(financial_value) FROM food_actions WHERE action_type = :actionType AND financial_value IS NOT NULL")
    fun getTotalFinancialValueByTypeFlow(actionType: String): Flow<Long?>
}
