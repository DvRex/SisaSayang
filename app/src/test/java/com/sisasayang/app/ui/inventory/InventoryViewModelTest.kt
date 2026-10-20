package com.sisasayang.app.ui.inventory

import com.sisasayang.app.data.local.dao.CustomStorageLocationDao
import com.sisasayang.app.data.local.dao.FoodActionDao
import com.sisasayang.app.data.local.dao.FoodDao
import com.sisasayang.app.data.local.entity.CustomStorageLocationEntity
import com.sisasayang.app.data.local.entity.FoodActionEntity
import com.sisasayang.app.data.local.entity.FoodEntity
import com.sisasayang.app.data.repository.FakeFoodActionDao
import com.sisasayang.app.data.repository.FoodRepositoryImpl
import com.sisasayang.app.domain.model.ExpiryStatusFilter
import com.sisasayang.app.domain.model.FoodAction
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.InventorySortOption
import com.sisasayang.app.domain.model.RecipeExecutionDeduction
import com.sisasayang.app.domain.model.StorageLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Reactive Fake DAO backing state changes dynamically with StateFlow.
 */
private class ReactiveFakeFoodDao : FoodDao {
    val foods = mutableListOf<FoodEntity>()
    val foodsFlow = MutableStateFlow<List<FoodEntity>>(emptyList())
    private var nextId = 1L

    private fun syncFlow() {
        foodsFlow.value = foods.toList()
    }

    override fun getActiveFoodsFlow(): Flow<List<FoodEntity>> {
        return foodsFlow.map { list -> list.filter { !it.isArchived } }
    }

    override fun getActiveFoodsByLocationFlow(location: String): Flow<List<FoodEntity>> {
        return foodsFlow.map { list -> list.filter { !it.isArchived && it.storageLocation == location } }
    }

    override fun getActiveFoodsByCustomLocationFlow(customLocation: String): Flow<List<FoodEntity>> {
        return foodsFlow.map { list ->
            list.filter { !it.isArchived && it.storageLocation == "OTHER" && it.customLocation == customLocation }
        }
    }

    override fun getDistinctUsedCustomLocationsFlow(): Flow<List<String>> {
        return foodsFlow.map { list ->
            list.filter { !it.isArchived && !it.customLocation.isNullOrBlank() }
                .mapNotNull { it.customLocation }
                .distinct()
        }
    }

    override suspend fun getFoodById(id: Long): FoodEntity? {
        return foods.find { it.id == id }
    }

    override fun getFoodByIdFlow(id: Long): Flow<FoodEntity?> {
        return foodsFlow.map { list -> list.find { it.id == id } }
    }

    override suspend fun insertFood(food: FoodEntity): Long {
        val id = if (food.id == 0L) nextId++ else food.id
        val newEntity = food.copy(id = id)
        foods.add(newEntity)
        syncFlow()
        return id
    }

    override suspend fun updateFood(food: FoodEntity): Int {
        val index = foods.indexOfFirst { it.id == food.id }
        return if (index != -1) {
            foods[index] = food
            syncFlow()
            1
        } else 0
    }

    override suspend fun deleteFood(food: FoodEntity): Int {
        val removed = foods.removeIf { it.id == food.id }
        if (removed) syncFlow()
        return if (removed) 1 else 0
    }

    override suspend fun deleteFoodById(id: Long): Int {
        val removed = foods.removeIf { it.id == id }
        if (removed) syncFlow()
        return if (removed) 1 else 0
    }

    override suspend fun archiveFood(id: Long, updatedAt: Long): Int {
        val index = foods.indexOfFirst { it.id == id }
        return if (index != -1) {
            foods[index] = foods[index].copy(isArchived = true, updatedAt = updatedAt)
            syncFlow()
            1
        } else 0
    }

    override fun getArchivedFoodsFlow(): Flow<List<FoodEntity>> {
        return foodsFlow.map { list -> list.filter { it.isArchived } }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class InventoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeFoodDao: ReactiveFakeFoodDao
    private lateinit var fakeActionDao: FakeFoodActionDao
    private lateinit var repository: FoodRepositoryImpl
    private lateinit var viewModel: InventoryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeFoodDao = ReactiveFakeFoodDao()
        fakeActionDao = FakeFoodActionDao()
        repository = FoodRepositoryImpl(
            foodDao = fakeFoodDao,
            foodActionDao = fakeActionDao
        )
        viewModel = InventoryViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state returns all active foods`() = runTest(testDispatcher) {
        val item1 = FoodItem(
            name = "Bayam",
            category = FoodCategory.VEGETABLES,
            initialQuantity = 2.0,
            quantity = 2.0,
            unit = FoodUnit.IKAT,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L
        )
        val item2 = FoodItem(
            name = "Daging Sapi",
            category = FoodCategory.FRESH_PROTEIN,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.KG,
            storageLocation = StorageLocation.FREEZER,
            entryDate = 1000L
        )
        repository.insertFood(item1)
        repository.insertFood(item2)

        advanceUntilIdle()

        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(2, state.totalCount)
        assertEquals(2, state.foodList.size)
    }

    @Test
    fun `filtering by custom location returns only matching custom foods`() = runTest(testDispatcher) {
        val standardItem = FoodItem(
            name = "Apel",
            category = FoodCategory.FRUITS,
            initialQuantity = 3.0,
            quantity = 3.0,
            unit = FoodUnit.BUAH,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L
        )
        val customItem1 = FoodItem(
            name = "Kue Kotak",
            category = FoodCategory.PROCESSED_FOOD,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.BUNGKUS,
            storageLocation = StorageLocation.OTHER,
            customLocation = "Kulkas Bersama Lt. 2",
            entryDate = 1000L
        )
        val customItem2 = FoodItem(
            name = "Biskuit",
            category = FoodCategory.PROCESSED_FOOD,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.BUNGKUS,
            storageLocation = StorageLocation.OTHER,
            customLocation = "Meja Pantry",
            entryDate = 1000L
        )
        repository.insertFood(standardItem)
        repository.insertFood(customItem1)
        repository.insertFood(customItem2)

        advanceUntilIdle()

        viewModel.selectFilter(StorageLocation.OTHER, "Kulkas Bersama Lt. 2")
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.selectedCustomLocation == "Kulkas Bersama Lt. 2" }
        assertEquals(1, state.foodList.size)
        assertEquals("Kue Kotak", state.foodList.first().name)
    }

    @Test
    fun `case-insensitive name search finds matching items regardless of casing`() = runTest(testDispatcher) {
        repository.insertFood(FoodItem(name = "Telur Ayam", category = FoodCategory.FRESH_PROTEIN, initialQuantity = 10.0, quantity = 10.0, unit = FoodUnit.BUTIR, storageLocation = StorageLocation.CHILLER, entryDate = 1000L))
        repository.insertFood(FoodItem(name = "Daging Ayam", category = FoodCategory.FRESH_PROTEIN, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.KG, storageLocation = StorageLocation.FREEZER, entryDate = 1000L))
        repository.insertFood(FoodItem(name = "Kangkung Segar", category = FoodCategory.VEGETABLES, initialQuantity = 2.0, quantity = 2.0, unit = FoodUnit.IKAT, storageLocation = StorageLocation.CHILLER, entryDate = 1000L))

        advanceUntilIdle()

        viewModel.setSearchQuery("aYaM")
        advanceUntilIdle()

        val state = viewModel.uiState.first { !it.isLoading && it.searchQuery == "aYaM" }
        assertEquals(2, state.foodList.size)
        assertTrue(state.foodList.any { it.name == "Telur Ayam" })
        assertTrue(state.foodList.any { it.name == "Daging Ayam" })
        assertFalse(state.foodList.any { it.name == "Kangkung Segar" })
    }

    @Test
    fun `search query ignores leading and trailing whitespace`() = runTest(testDispatcher) {
        repository.insertFood(FoodItem(name = "Wortel Segar", category = FoodCategory.VEGETABLES, initialQuantity = 3.0, quantity = 3.0, unit = FoodUnit.BUAH, storageLocation = StorageLocation.CHILLER, entryDate = 1000L))
        repository.insertFood(FoodItem(name = "Tomat Merah", category = FoodCategory.VEGETABLES, initialQuantity = 4.0, quantity = 4.0, unit = FoodUnit.BUAH, storageLocation = StorageLocation.CHILLER, entryDate = 1000L))

        advanceUntilIdle()

        viewModel.setSearchQuery("   wortel   ")
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.searchQuery.contains("wortel") }
        assertEquals(1, state.foodList.size)
        assertEquals("Wortel Segar", state.foodList.first().name)
    }

    @Test
    fun `clearing search query restores full inventory results`() = runTest(testDispatcher) {
        repository.insertFood(FoodItem(name = "Apel Fuji", category = FoodCategory.FRUITS, initialQuantity = 2.0, quantity = 2.0, unit = FoodUnit.BUAH, storageLocation = StorageLocation.CHILLER, entryDate = 1000L))
        repository.insertFood(FoodItem(name = "Jeruk Manis", category = FoodCategory.FRUITS, initialQuantity = 5.0, quantity = 5.0, unit = FoodUnit.BUAH, storageLocation = StorageLocation.ROOM_TEMP, entryDate = 1000L))

        advanceUntilIdle()

        viewModel.setSearchQuery("Apel")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.first { it.searchQuery == "Apel" }.foodList.size)

        viewModel.clearSearchQuery()
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.searchQuery.isEmpty() }
        assertEquals(2, state.foodList.size)
        assertEquals(2, state.totalCount)
    }

    @Test
    fun `search combined with category filtering`() = runTest(testDispatcher) {
        repository.insertFood(FoodItem(name = "Sop Sayur", category = FoodCategory.COOKED_LEFTOVER, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.PORSI, storageLocation = StorageLocation.CHILLER, entryDate = 1000L))
        repository.insertFood(FoodItem(name = "Sayur Bayam", category = FoodCategory.VEGETABLES, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.IKAT, storageLocation = StorageLocation.CHILLER, entryDate = 1000L))
        repository.insertFood(FoodItem(name = "Sayur Asem", category = FoodCategory.COOKED_LEFTOVER, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.PORSI, storageLocation = StorageLocation.CHILLER, entryDate = 1000L))

        advanceUntilIdle()

        viewModel.setSearchQuery("Sayur")
        viewModel.selectCategory(FoodCategory.COOKED_LEFTOVER)
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.selectedCategory == FoodCategory.COOKED_LEFTOVER && it.searchQuery == "Sayur" }
        assertEquals(2, state.foodList.size)
        assertTrue(state.foodList.all { it.category == FoodCategory.COOKED_LEFTOVER })
        assertFalse(state.foodList.any { it.category == FoodCategory.VEGETABLES })
    }

    @Test
    fun `search combined with expiry-status filtering`() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        val expired = now - 86_400_000L // -1 day
        val expiringSoon = now + 86_400_000L // +1 day
        val safe = now + 10 * 86_400_000L // +10 days

        repository.insertFood(FoodItem(name = "Susu Kedaluwarsa", category = FoodCategory.DAIRY, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUNGKUS, storageLocation = StorageLocation.CHILLER, entryDate = now - 5000L, expiryDate = expired))
        repository.insertFood(FoodItem(name = "Susu Segera Basi", category = FoodCategory.DAIRY, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUNGKUS, storageLocation = StorageLocation.CHILLER, entryDate = now - 5000L, expiryDate = expiringSoon))
        repository.insertFood(FoodItem(name = "Susu Segar Aman", category = FoodCategory.DAIRY, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUNGKUS, storageLocation = StorageLocation.CHILLER, entryDate = now - 5000L, expiryDate = safe))

        advanceUntilIdle()

        // 1. Filter Expired with search "Susu"
        viewModel.setSearchQuery("Susu")
        viewModel.selectStatus(ExpiryStatusFilter.EXPIRED)
        advanceUntilIdle()
        val expiredState = viewModel.uiState.first { it.selectedStatus == ExpiryStatusFilter.EXPIRED }
        assertEquals(1, expiredState.foodList.size)
        assertEquals("Susu Kedaluwarsa", expiredState.foodList.first().name)

        // 2. Filter Expiring Soon
        viewModel.selectStatus(ExpiryStatusFilter.EXPIRING_SOON)
        advanceUntilIdle()
        val soonState = viewModel.uiState.first { it.selectedStatus == ExpiryStatusFilter.EXPIRING_SOON }
        assertEquals(1, soonState.foodList.size)
        assertEquals("Susu Segera Basi", soonState.foodList.first().name)

        // 3. Filter Safe
        viewModel.selectStatus(ExpiryStatusFilter.SAFE)
        advanceUntilIdle()
        val safeState = viewModel.uiState.first { it.selectedStatus == ExpiryStatusFilter.SAFE }
        assertEquals(1, safeState.foodList.size)
        assertEquals("Susu Segar Aman", safeState.foodList.first().name)
    }

    @Test
    fun `items without expiry dates never accidentally appear as urgent`() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        repository.insertFood(FoodItem(name = "Garam Dapur", category = FoodCategory.STAPLE_SEASONING, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUNGKUS, storageLocation = StorageLocation.ROOM_TEMP, entryDate = now - 10000L, expiryDate = null))
        repository.insertFood(FoodItem(name = "Beras Putih", category = FoodCategory.STAPLE_SEASONING, initialQuantity = 5.0, quantity = 5.0, unit = FoodUnit.KG, storageLocation = StorageLocation.ROOM_TEMP, entryDate = now - 10000L, expiryDate = null))
        repository.insertFood(FoodItem(name = "Tahu Kuning", category = FoodCategory.FRESH_PROTEIN, initialQuantity = 2.0, quantity = 2.0, unit = FoodUnit.BUAH, storageLocation = StorageLocation.CHILLER, entryDate = now, expiryDate = now + 86_400_000L))

        advanceUntilIdle()

        // Expiry status filter for EXPIRED should return 0 items
        viewModel.selectStatus(ExpiryStatusFilter.EXPIRED)
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.first { it.selectedStatus == ExpiryStatusFilter.EXPIRED }.foodList.size)

        // Expiry status filter for EXPIRING_SOON should only return Tahu Kuning
        viewModel.selectStatus(ExpiryStatusFilter.EXPIRING_SOON)
        advanceUntilIdle()
        val soonList = viewModel.uiState.first { it.selectedStatus == ExpiryStatusFilter.EXPIRING_SOON }.foodList
        assertEquals(1, soonList.size)
        assertEquals("Tahu Kuning", soonList.first().name)

        // Sorting by EXPIRY_PRIORITY should put Tahu Kuning first and Garam/Beras last
        viewModel.selectStatus(ExpiryStatusFilter.ALL)
        viewModel.selectSort(InventorySortOption.EXPIRY_PRIORITY)
        advanceUntilIdle()
        val priorityList = viewModel.uiState.first { it.selectedSort == InventorySortOption.EXPIRY_PRIORITY }.foodList
        assertEquals(3, priorityList.size)
        assertEquals("Tahu Kuning", priorityList[0].name)
        assertNull(priorityList[1].expiryDate)
        assertNull(priorityList[2].expiryDate)
    }

    @Test
    fun `sorting by EXPIRY_PRIORITY orders expired, expiring soon, safe, then null expiry dates last`() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        val expired = now - 10_000L
        val soon = now + 86_400_000L
        val safe = now + 7 * 86_400_000L

        repository.insertFood(FoodItem(name = "Bawang (Tanpa Exp)", category = FoodCategory.STAPLE_SEASONING, initialQuantity = 5.0, quantity = 5.0, unit = FoodUnit.BUAH, storageLocation = StorageLocation.ROOM_TEMP, entryDate = now, expiryDate = null))
        repository.insertFood(FoodItem(name = "Tempe (Aman)", category = FoodCategory.FRESH_PROTEIN, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUAH, storageLocation = StorageLocation.CHILLER, entryDate = now, expiryDate = safe))
        repository.insertFood(FoodItem(name = "Ikan (Kedaluwarsa)", category = FoodCategory.FRESH_PROTEIN, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUAH, storageLocation = StorageLocation.CHILLER, entryDate = now, expiryDate = expired))
        repository.insertFood(FoodItem(name = "Telur (Segera Exp)", category = FoodCategory.FRESH_PROTEIN, initialQuantity = 2.0, quantity = 2.0, unit = FoodUnit.BUTIR, storageLocation = StorageLocation.CHILLER, entryDate = now, expiryDate = soon))

        advanceUntilIdle()

        viewModel.selectSort(InventorySortOption.EXPIRY_PRIORITY)
        advanceUntilIdle()

        val list = viewModel.uiState.first { !it.isLoading && it.totalCount == 4 && it.selectedSort == InventorySortOption.EXPIRY_PRIORITY }.foodList
        assertEquals(4, list.size)
        assertEquals("Ikan (Kedaluwarsa)", list[0].name)
        assertEquals("Telur (Segera Exp)", list[1].name)
        assertEquals("Tempe (Aman)", list[2].name)
        assertEquals("Bawang (Tanpa Exp)", list[3].name)
    }

    @Test
    fun `sorting by EXPIRY_DATE orders earliest valid date first with null dates at end`() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        val date1 = now + 86_400_000L
        val date2 = now + 3 * 86_400_000L
        val date3 = now + 10 * 86_400_000L

        repository.insertFood(FoodItem(name = "Tanpa Exp", category = FoodCategory.STAPLE_SEASONING, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUNGKUS, storageLocation = StorageLocation.ROOM_TEMP, entryDate = now, expiryDate = null))
        repository.insertFood(FoodItem(name = "Exp Terjauh", category = FoodCategory.DAIRY, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUNGKUS, storageLocation = StorageLocation.CHILLER, entryDate = now, expiryDate = date3))
        repository.insertFood(FoodItem(name = "Exp Terdekat", category = FoodCategory.FRESH_PROTEIN, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.KG, storageLocation = StorageLocation.CHILLER, entryDate = now, expiryDate = date1))
        repository.insertFood(FoodItem(name = "Exp Sedang", category = FoodCategory.VEGETABLES, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.IKAT, storageLocation = StorageLocation.CHILLER, entryDate = now, expiryDate = date2))

        advanceUntilIdle()

        viewModel.selectSort(InventorySortOption.EXPIRY_DATE)
        advanceUntilIdle()

        val list = viewModel.uiState.first { !it.isLoading && it.totalCount == 4 && it.selectedSort == InventorySortOption.EXPIRY_DATE }.foodList
        assertEquals(4, list.size)
        assertEquals("Exp Terdekat", list[0].name)
        assertEquals("Exp Sedang", list[1].name)
        assertEquals("Exp Terjauh", list[2].name)
        assertEquals("Tanpa Exp", list[3].name)
    }

    @Test
    fun `sorting by NAME_ASC and NAME_DESC`() = runTest(testDispatcher) {
        repository.insertFood(FoodItem(name = "Cuka", category = FoodCategory.STAPLE_SEASONING, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUNGKUS, storageLocation = StorageLocation.ROOM_TEMP, entryDate = 1000L))
        repository.insertFood(FoodItem(name = "Apel", category = FoodCategory.FRUITS, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.BUAH, storageLocation = StorageLocation.ROOM_TEMP, entryDate = 1000L))
        repository.insertFood(FoodItem(name = "Bayam", category = FoodCategory.VEGETABLES, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.IKAT, storageLocation = StorageLocation.ROOM_TEMP, entryDate = 1000L))

        advanceUntilIdle()

        // Name A-Z
        viewModel.selectSort(InventorySortOption.NAME_ASC)
        advanceUntilIdle()
        val ascList = viewModel.uiState.first { !it.isLoading && it.totalCount == 3 && it.selectedSort == InventorySortOption.NAME_ASC }.foodList
        assertEquals(listOf("Apel", "Bayam", "Cuka"), ascList.map { it.name })

        // Name Z-A
        viewModel.selectSort(InventorySortOption.NAME_DESC)
        advanceUntilIdle()
        val descList = viewModel.uiState.first { !it.isLoading && it.totalCount == 3 && it.selectedSort == InventorySortOption.NAME_DESC }.foodList
        assertEquals(listOf("Cuka", "Bayam", "Apel"), descList.map { it.name })
    }

    @Test
    fun `empty inventory vs no search results vs filter no-results state flags`() = runTest(testDispatcher) {
        advanceUntilIdle()

        // 1. Genuine Empty Inventory (State A)
        val emptyState = viewModel.uiState.first { !it.isLoading }
        assertEquals(0, emptyState.totalCount)
        assertEquals(0, emptyState.foodList.size)
        assertFalse(emptyState.isFilterOrSearchActive)

        // Insert items
        repository.insertFood(FoodItem(name = "Kentang", category = FoodCategory.VEGETABLES, initialQuantity = 2.0, quantity = 2.0, unit = FoodUnit.KG, storageLocation = StorageLocation.ROOM_TEMP, entryDate = 1000L))
        advanceUntilIdle()

        // 2. Search Only No Results (State B)
        viewModel.setSearchQuery("Wortel")
        advanceUntilIdle()
        val searchOnlyState = viewModel.uiState.first { it.searchQuery == "Wortel" }
        assertEquals(1, searchOnlyState.totalCount)
        assertEquals(0, searchOnlyState.foodList.size)
        assertTrue(searchOnlyState.isSearchOnlyActive)
        assertFalse(searchOnlyState.isFilterOnlyActive)
        assertFalse(searchOnlyState.isSearchAndFilterActive)

        // 3. Filter Only No Results (State C)
        viewModel.clearSearchQuery()
        viewModel.selectCategory(FoodCategory.FRESH_PROTEIN)
        advanceUntilIdle()
        val filterOnlyState = viewModel.uiState.first { it.selectedCategory == FoodCategory.FRESH_PROTEIN && it.searchQuery.isEmpty() }
        assertEquals(1, filterOnlyState.totalCount)
        assertEquals(0, filterOnlyState.foodList.size)
        assertTrue(filterOnlyState.isFilterOnlyActive)
        assertFalse(filterOnlyState.isSearchOnlyActive)
        assertFalse(filterOnlyState.isSearchAndFilterActive)

        // 4. Search and Filter Together No Results (State D)
        viewModel.setSearchQuery("Kentang") // Name matches, but category doesn't
        advanceUntilIdle()
        val searchAndFilterState = viewModel.uiState.first { it.searchQuery == "Kentang" && it.selectedCategory == FoodCategory.FRESH_PROTEIN }
        assertEquals(1, searchAndFilterState.totalCount)
        assertEquals(0, searchAndFilterState.foodList.size)
        assertTrue(searchAndFilterState.isSearchAndFilterActive)
    }

    @Test
    fun `resetting filters clears search, category, status, and location while preserving selected sort`() = runTest(testDispatcher) {
        viewModel.setSearchQuery("Beras")
        viewModel.selectCategory(FoodCategory.STAPLE_SEASONING)
        viewModel.selectStatus(ExpiryStatusFilter.SAFE)
        viewModel.selectFilter(StorageLocation.ROOM_TEMP)
        viewModel.selectSort(InventorySortOption.NAME_DESC)

        advanceUntilIdle()
        assertTrue(viewModel.uiState.first { it.searchQuery == "Beras" }.isFilterOrSearchActive)

        viewModel.resetFilters()
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.searchQuery.isEmpty() }
        assertFalse(state.isFilterOrSearchActive)
        assertNull(state.selectedCategory)
        assertEquals(ExpiryStatusFilter.ALL, state.selectedStatus)
        assertNull(state.selectedLocation)
        assertEquals(InventorySortOption.NAME_DESC, state.selectedSort) // sort preserved
    }

    @Test
    fun `inventory updates after food actions reflect dynamically in uiState`() = runTest(testDispatcher) {
        val foodId = repository.insertFood(
            FoodItem(
                name = "Telur Ayam",
                category = FoodCategory.FRESH_PROTEIN,
                initialQuantity = 5.0,
                quantity = 5.0,
                unit = FoodUnit.BUTIR,
                storageLocation = StorageLocation.CHILLER,
                entryDate = 1000L,
                purchasePrice = 10_000L
            )
        )
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.first { !it.isLoading }.foodList.size)

        // Perform CONSUMED food action depleting full stock
        repository.recordConsumption(
            foodId = foodId,
            quantity = 5.0
        )
        advanceUntilIdle()

        // Depleted item is archived; active inventory now has 0 items
        val state = viewModel.uiState.first { it.totalCount == 0 }
        assertEquals(0, state.foodList.size)
        assertEquals(0, state.totalCount)
    }

    @Test
    fun `inventory updates after recipe execution reflect dynamically in uiState`() = runTest(testDispatcher) {
        val nasiId = repository.insertFood(
            FoodItem(
                name = "Nasi Putih",
                category = FoodCategory.STAPLE_SEASONING,
                initialQuantity = 1.0,
                quantity = 1.0,
                unit = FoodUnit.PORSI,
                storageLocation = StorageLocation.ROOM_TEMP,
                entryDate = 1000L
            )
        )
        val telurId = repository.insertFood(
            FoodItem(
                name = "Telur Ayam",
                category = FoodCategory.FRESH_PROTEIN,
                initialQuantity = 2.0,
                quantity = 2.0,
                unit = FoodUnit.BUTIR,
                storageLocation = StorageLocation.CHILLER,
                entryDate = 1000L
            )
        )
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.first { !it.isLoading }.foodList.size)

        // Execute recipe that completely depletes Nasi Putih and partially uses Telur
        repository.executeRecipeRescue(
            recipeName = "Nasi Goreng Telur",
            deductions = listOf(
                RecipeExecutionDeduction(foodId = nasiId, quantity = 1.0),
                RecipeExecutionDeduction(foodId = telurId, quantity = 1.0)
            )
        )
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.foodList.size == 1 }
        assertEquals(1, state.foodList.size)
        assertEquals("Telur Ayam", state.foodList.first().name)
        assertEquals(1.0, state.foodList.first().quantity, 0.001)
    }

    @Test
    fun `allFoods in uiState preserves complete active inventory even when filters are active`() = runTest(testDispatcher) {
        repository.insertFood(FoodItem(name = "Kangkung", category = FoodCategory.VEGETABLES, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.IKAT, storageLocation = StorageLocation.CHILLER, entryDate = 1000L))
        repository.insertFood(FoodItem(name = "Ayam Potong", category = FoodCategory.FRESH_PROTEIN, initialQuantity = 1.0, quantity = 1.0, unit = FoodUnit.KG, storageLocation = StorageLocation.FREEZER, entryDate = 1000L))

        advanceUntilIdle()

        // Filter inventory by VEGETABLES
        viewModel.selectCategory(FoodCategory.VEGETABLES)
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.selectedCategory == FoodCategory.VEGETABLES }
        assertEquals(1, state.foodList.size) // filtered for inventory screen
        assertEquals(2, state.allFoods.size) // preserved full list for Home and RescueMeal
        assertEquals(2, state.totalCount)
    }
}
