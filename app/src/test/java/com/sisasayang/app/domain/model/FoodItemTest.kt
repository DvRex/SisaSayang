package com.sisasayang.app.domain.model

import com.sisasayang.app.data.local.entity.toDomain
import com.sisasayang.app.data.local.entity.toEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FoodItemTest {

    @Test
    fun `formattedQuantity - formats whole number correctly without decimal zero`() {
        val item = FoodItem(
            name = "Telur",
            category = FoodCategory.FRESH_PROTEIN,
            initialQuantity = 10.0,
            quantity = 10.0,
            unit = FoodUnit.BUTIR,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L
        )
        assertEquals("10 butir", item.formattedQuantity)
    }

    @Test
    fun `formattedQuantity - formats decimal numbers correctly`() {
        val item = FoodItem(
            name = "Beras",
            category = FoodCategory.STAPLE_SEASONING,
            initialQuantity = 2.5,
            quantity = 2.5,
            unit = FoodUnit.KG,
            storageLocation = StorageLocation.ROOM_TEMP,
            entryDate = 1000L
        )
        assertEquals("2.5 kg", item.formattedQuantity)
    }

    @Test
    fun `formattedPrice - null price displays Tidak dicatat`() {
        val item = FoodItem(
            name = "Sayur Asem",
            category = FoodCategory.COOKED_LEFTOVER,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.PORSI,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L,
            purchasePrice = null
        )
        assertEquals("Tidak dicatat", item.formattedPrice)
    }

    @Test
    fun `formattedPrice - 0L price displays Gratis (Rp 0)`() {
        val item = FoodItem(
            name = "Makanan Syukuran",
            category = FoodCategory.COOKED_LEFTOVER,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.PORSI,
            storageLocation = StorageLocation.ROOM_TEMP,
            entryDate = 1000L,
            purchasePrice = 0L
        )
        assertEquals("Gratis (Rp 0)", item.formattedPrice)
    }

    @Test
    fun `formattedPrice - positive price formats with currency separator`() {
        val item = FoodItem(
            name = "Daging Ayam",
            category = FoodCategory.FRESH_PROTEIN,
            initialQuantity = 1.0,
            quantity = 1.0,
            unit = FoodUnit.KG,
            storageLocation = StorageLocation.FREEZER,
            entryDate = 1000L,
            purchasePrice = 35000L
        )
        assertEquals("Rp 35.000", item.formattedPrice)
    }

    @Test
    fun `mapping - toEntity and toDomain preserve all fields including null price and zero price`() {
        val domainItemNullPrice = FoodItem(
            id = 1L,
            name = "Kangkung",
            category = FoodCategory.VEGETABLES,
            initialQuantity = 2.0,
            quantity = 2.0,
            unit = FoodUnit.IKAT,
            storageLocation = StorageLocation.CHILLER,
            entryDate = 1000L,
            expiryDate = 2000L,
            purchasePrice = null,
            allocatedPrice = 0L,
            notes = "Segar",
            isArchived = false
        )

        val entityNullPrice = domainItemNullPrice.toEntity()
        assertNull(entityNullPrice.purchasePrice)
        assertEquals(domainItemNullPrice, entityNullPrice.toDomain())

        val domainItemZeroPrice = domainItemNullPrice.copy(
            id = 2L,
            purchasePrice = 0L
        )
        val entityZeroPrice = domainItemZeroPrice.toEntity()
        assertEquals(0L, entityZeroPrice.purchasePrice)
        assertEquals(domainItemZeroPrice, entityZeroPrice.toDomain())
    }
}
