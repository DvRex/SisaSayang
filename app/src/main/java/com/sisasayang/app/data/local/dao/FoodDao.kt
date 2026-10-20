package com.sisasayang.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sisasayang.app.data.local.entity.FoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {

    @Query(
        """
        SELECT * FROM foods 
        WHERE is_archived = 0 
        ORDER BY 
            CASE WHEN expiry_date IS NULL THEN 1 ELSE 0 END ASC, 
            expiry_date ASC, 
            created_at DESC
        """
    )
    fun getActiveFoodsFlow(): Flow<List<FoodEntity>>

    @Query(
        """
        SELECT * FROM foods 
        WHERE is_archived = 0 AND storage_location = :location 
        ORDER BY 
            CASE WHEN expiry_date IS NULL THEN 1 ELSE 0 END ASC, 
            expiry_date ASC, 
            created_at DESC
        """
    )
    fun getActiveFoodsByLocationFlow(location: String): Flow<List<FoodEntity>>

    @Query(
        """
        SELECT * FROM foods 
        WHERE is_archived = 0 AND storage_location = 'OTHER' AND custom_storage_location = :customLocation 
        ORDER BY 
            CASE WHEN expiry_date IS NULL THEN 1 ELSE 0 END ASC, 
            expiry_date ASC, 
            created_at DESC
        """
    )
    fun getActiveFoodsByCustomLocationFlow(customLocation: String): Flow<List<FoodEntity>>

    @Query(
        """
        SELECT DISTINCT custom_storage_location FROM foods 
        WHERE is_archived = 0 AND custom_storage_location IS NOT NULL AND custom_storage_location != '' 
        ORDER BY custom_storage_location COLLATE NOCASE ASC
        """
    )
    fun getDistinctUsedCustomLocationsFlow(): Flow<List<String>>

    @Query("SELECT * FROM foods WHERE id = :id LIMIT 1")
    suspend fun getFoodById(id: Long): FoodEntity?

    @Query("SELECT * FROM foods WHERE id = :id LIMIT 1")
    fun getFoodByIdFlow(id: Long): Flow<FoodEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodEntity): Long

    @Update
    suspend fun updateFood(food: FoodEntity): Int

    @Delete
    suspend fun deleteFood(food: FoodEntity): Int

    @Query("DELETE FROM foods WHERE id = :id")
    suspend fun deleteFoodById(id: Long): Int

    @Query("UPDATE foods SET is_archived = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun archiveFood(id: Long, updatedAt: Long): Int

    @Query("SELECT * FROM foods WHERE is_archived = 1 ORDER BY updated_at DESC")
    fun getArchivedFoodsFlow(): Flow<List<FoodEntity>>
}
