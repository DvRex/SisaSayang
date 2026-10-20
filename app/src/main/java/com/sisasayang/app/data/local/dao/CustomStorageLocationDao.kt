package com.sisasayang.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sisasayang.app.data.local.entity.CustomStorageLocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomStorageLocationDao {

    @Query("SELECT * FROM custom_storage_locations ORDER BY name COLLATE NOCASE ASC")
    fun getAllLocationsFlow(): Flow<List<CustomStorageLocationEntity>>

    @Query("SELECT * FROM custom_storage_locations ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllLocations(): List<CustomStorageLocationEntity>

    @Query("SELECT name FROM custom_storage_locations ORDER BY name COLLATE NOCASE ASC")
    fun getAllLocationNamesFlow(): Flow<List<String>>

    @Query("SELECT * FROM custom_storage_locations WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findByName(name: String): CustomStorageLocationEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(location: CustomStorageLocationEntity): Long

    @Query("DELETE FROM custom_storage_locations WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
