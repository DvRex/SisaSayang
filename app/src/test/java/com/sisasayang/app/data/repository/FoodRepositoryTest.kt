package com.sisasayang.app.data.repository

import com.sisasayang.app.data.local.dao.FoodDao
import com.sisasayang.app.data.local.entity.FoodEntity
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.StorageLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeFoodDao : FoodDao {
    val foods = mutableListOf<FoodEntity>()
    private var nextId = 1L

    override fun getActiveFoodsFlow(): Flow<List<FoodEntity>> {
        return flowOf(foods.filter { !it.isArchived })
    }

    override fun getActiveFoodsByLocationFlow(location: String): Flow<List<FoodEntity>> {
        return flowOf(foods.filter { !it.isArchived && it.storageLocation == location })
    }

    override fun getActiveFoodsByCustomLocationFlow(customLocation: String): Flow<List<FoodEntity>> {
        return flowOf(foods.filter { !it.isArchived && it.storageLocation == "OTHER" && it.customLocation == customLocation })
    }

    override fun getDistinctUsedCustomLocationsFlow(): Flow<List<String>> {
        return flowOf(foods.filter { !it.isArchived && !it.customLocation.isNullOrBlank() }.mapNotNull { it.customLocation }.distinct())
    }

    override suspend fun getFoodById(id: Long): FoodEntity? {
        return foods.find { it.id == id }
    }

    override fun getFoodByIdFlow(id: Long): Flow<FoodEntity?> {
        return flowOf(foods.find { it.id == id })
    }

    override suspend fun insertFood(food: FoodEntity): Long {
        val id = if (food.id == 0L) nextId++ else food.id
        val newEntity = food.copy(id = id)
        foods.add(newEntity)
        return id
    }

    override suspend fun updateFood(food: FoodEntity): Int {
        val index = foods.indexOfFirst { it.id == food.id }
        return if (index != -1) {
            foods[index] = food
            1
        } else 0
    }

    override suspend fun deleteFood(food: FoodEntity): Int {
        return if (foods.removeIf { it.id == food.id }) 1 else 0
    }

    override suspend fun deleteFoodById(id: Long): Int {
        return if (foods.removeIf { it.id == id }) 1 else 0
    }

    override suspend fun archiveFood(id: Long, updatedAt: Long): Int {
        val index = foods.indexOfFirst { it.id == id }
        return if (index != -1) {
            foods[index] = foods[index].copy(isArchived = true, updatedAt = updatedAt)
            1
        } else 0
    }

    override fun getArchivedFoodsFlow(): Flow<List<FoodEntity>> {
        return flowOf(foods.filter { it.isArchived })
    }
}

class FoodRepositoryTest {

    private lateinit var fakeDao: FakeFoodDao
    private lateinit var repository: FoodRepositoryImpl

    @Before
    fun setUp() {
        fakeDao = FakeFoodDao()
        repository = FoodRepositoryImpl(fakeDao)
    }

    @Test
    fun `insertFood - saves item and generates unique ID`() = runTest {
        val item = FoodItem(
            name = "Bayam Hijau",
            category = FoodCategory.VEGETABLES,
            initialQuantity = 2.0,
            quantity = 2.0,
            unit = FoodUnit.IKAT,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L
        )

        val id = repository.insertFood(item)
        assertTrue(id > 0L)

        val retrieved = repository.getFoodByIdSync(id)
        assertNotNull(retrieved)
        assertEquals("Bayam Hijau", retrieved?.name)
        assertEquals(StorageLocation.CHILLER, retrieved?.storageLocation)
    }

    @Test
    fun `getActiveFoods - returns active items and ignores archived`() = runTest {
        val item1 = FoodItem(
            name = "Wortel",
            category = FoodCategory.VEGETABLES,
            initialQuantity = 3.0,
            quantity = 3.0,
            unit = FoodUnit.BUAH,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L
        )
        val item2 = FoodItem(
            name = "Daging Sapi",
            category = FoodCategory.FRESH_PROTEIN,
            initialQuantity = 1.0,
            quantity = 0.0,
            unit = FoodUnit.KG,
            storageLocation = StorageLocation.FREEZER,
            entryDate = 1000L,
            isArchived = true
        )

        repository.insertFood(item1)
        repository.insertFood(item2)

        val activeFoods = repository.getActiveFoods().first()
        assertEquals(1, activeFoods.size)
        assertEquals("Wortel", activeFoods[0].name)
    }

    @Test
    fun `getActiveFoodsByLocation - filters items by location`() = runTest {
        val chillerItem = FoodItem(
            name = "Susu UHT",
            category = FoodCategory.DAIRY,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.LITER,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L
        )
        val freezerItem = FoodItem(
            name = "Nugget Ayam",
            category = FoodCategory.PROCESSED_FOOD,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.BUNGKUS,
            storageLocation = StorageLocation.FREEZER,
            entryDate = 1000L
        )

        repository.insertFood(chillerItem)
        repository.insertFood(freezerItem)

        val chillerFoods = repository.getActiveFoodsByLocation(StorageLocation.CHILLER).first()
        assertEquals(1, chillerFoods.size)
        assertEquals("Susu UHT", chillerFoods[0].name)

        val freezerFoods = repository.getActiveFoodsByLocation(StorageLocation.FREEZER).first()
        assertEquals(1, freezerFoods.size)
        assertEquals("Nugget Ayam", freezerFoods[0].name)
    }

    @Test
    fun `updateFood - updates existing item in database`() = runTest {
        val originalItem = FoodItem(
            name = "Tempe",
            category = FoodCategory.FRESH_PROTEIN,
            initialQuantity = 2.0,
            quantity = 2.0,
            unit = FoodUnit.BUAH,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L
        )
        val id = repository.insertFood(originalItem)

        val updatedItem = originalItem.copy(
            id = id,
            name = "Tempe Goreng",
            quantity = 1.0
        )
        repository.updateFood(updatedItem)

        val fetched = repository.getFoodByIdSync(id)
        assertNotNull(fetched)
        assertEquals("Tempe Goreng", fetched?.name)
        assertEquals(1.0, fetched?.quantity ?: 0.0, 0.001)
    }

    @Test
    fun `deleteFood - removes item completely`() = runTest {
        val item = FoodItem(
            name = "Tahu",
            category = FoodCategory.FRESH_PROTEIN,
            initialQuantity = 5.0,
            quantity = 5.0,
            unit = FoodUnit.BUAH,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L
        )
        val id = repository.insertFood(item)
        assertNotNull(repository.getFoodByIdSync(id))

        repository.deleteFood(id)
        assertNull(repository.getFoodByIdSync(id))
    }

    @Test
    fun `insertFood - supports opened package fields and custom location`() = runTest {
        val item = FoodItem(
            name = "Susu UHT",
            category = FoodCategory.DAIRY,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.LITER,
            storageLocation = StorageLocation.OTHER,
            customLocation = "Kulkas Bersama Lt. 2",
            entryDate = 1000L,
            expiryDate = 5000L,
            isOpened = true,
            openedDate = 1500L,
            openedExpiryDate = 3000L
        )
        val id = repository.insertFood(item)
        val fetched = repository.getFoodByIdSync(id)

        assertNotNull(fetched)
        assertEquals(true, fetched?.isOpened)
        assertEquals(1500L, fetched?.openedDate)
        assertEquals(3000L, fetched?.openedExpiryDate)
        assertEquals(StorageLocation.OTHER, fetched?.storageLocation)
        assertEquals("Kulkas Bersama Lt. 2", fetched?.customLocation)
        assertEquals("Kulkas Bersama Lt. 2", fetched?.displayLocation)
    }

    @Test
    fun `getActiveFoodsByCustomLocation - filters correctly`() = runTest {
        val item1 = FoodItem(
            name = "Keju Cheddar",
            category = FoodCategory.DAIRY,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.BUNGKUS,
            storageLocation = StorageLocation.OTHER,
            customLocation = "Kulkas Bersama Lt. 2",
            entryDate = 1000L
        )
        val item2 = FoodItem(
            name = "Roti Tawar",
            category = FoodCategory.STAPLE_SEASONING,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.BUNGKUS,
            storageLocation = StorageLocation.OTHER,
            customLocation = "Meja Pantry",
            entryDate = 1000L
        )
        repository.insertFood(item1)
        repository.insertFood(item2)

        val filtered = repository.getActiveFoodsByCustomLocation("Kulkas Bersama Lt. 2").first()
        assertEquals(1, filtered.size)
        assertEquals("Keju Cheddar", filtered.first().name)
    }
}
