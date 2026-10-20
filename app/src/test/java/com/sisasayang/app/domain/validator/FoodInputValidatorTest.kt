package com.sisasayang.app.domain.validator

import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.StorageLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodInputValidatorTest {

    private val now = 1776272400000L // arbitrary fixed timestamp for test predictability
    private val oneDayMillis = 86_400_000L

    @Test
    fun `validateName - blank or empty returns error`() {
        val errorEmpty = FoodInputValidator.validateName("")
        assertEquals("Nama makanan tidak boleh kosong", errorEmpty)

        val errorBlank = FoodInputValidator.validateName("   ")
        assertEquals("Nama makanan tidak boleh kosong", errorBlank)
    }

    @Test
    fun `validateName - less than 2 characters returns error`() {
        val error = FoodInputValidator.validateName("A")
        assertEquals("Nama makanan minimal 2 karakter", error)

        val errorTrimmed = FoodInputValidator.validateName(" A ")
        assertEquals("Nama makanan minimal 2 karakter", errorTrimmed)
    }

    @Test
    fun `validateName - more than 50 characters returns error`() {
        val longName = "A".repeat(51)
        val error = FoodInputValidator.validateName(longName)
        assertEquals("Nama makanan maksimal 50 karakter", error)
    }

    @Test
    fun `validateName - valid length returns null`() {
        assertNull(FoodInputValidator.validateName("Bayam"))
        assertNull(FoodInputValidator.validateName("A".repeat(50)))
        assertNull(FoodInputValidator.validateName("AB"))
    }

    @Test
    fun `validateQuantity - zero or negative returns error`() {
        assertEquals("Jumlah harus lebih besar dari 0", FoodInputValidator.validateQuantity(null, FoodUnit.BUAH))
        assertEquals("Jumlah harus lebih besar dari 0", FoodInputValidator.validateQuantity(0.0, FoodUnit.BUAH))
        assertEquals("Jumlah harus lebih besar dari 0", FoodInputValidator.validateQuantity(-1.0, FoodUnit.KG))
    }

    @Test
    fun `validateQuantity - discrete unit with decimal returns error`() {
        val error = FoodInputValidator.validateQuantity(1.5, FoodUnit.BUAH)
        assertEquals("Satuan buah harus berupa bilangan bulat", error)

        val errorButir = FoodInputValidator.validateQuantity(2.2, FoodUnit.BUTIR)
        assertEquals("Satuan butir harus berupa bilangan bulat", errorButir)

        val errorPorsi = FoodInputValidator.validateQuantity(0.5, FoodUnit.PORSI)
        assertEquals("Satuan porsi harus berupa bilangan bulat", errorPorsi)
    }

    @Test
    fun `validateQuantity - discrete unit with integer returns valid`() {
        assertNull(FoodInputValidator.validateQuantity(1.0, FoodUnit.BUAH))
        assertNull(FoodInputValidator.validateQuantity(10.0, FoodUnit.BUTIR))
        assertNull(FoodInputValidator.validateQuantity(2.0, FoodUnit.BUNGKUS))
    }

    @Test
    fun `validateQuantity - metric unit with decimal returns valid`() {
        assertNull(FoodInputValidator.validateQuantity(0.5, FoodUnit.KG))
        assertNull(FoodInputValidator.validateQuantity(250.0, FoodUnit.GRAM))
        assertNull(FoodInputValidator.validateQuantity(1.25, FoodUnit.LITER))
        assertNull(FoodInputValidator.validateQuantity(50.0, FoodUnit.ML))
    }

    @Test
    fun `validateQuantity - metric unit with more than 2 decimal places returns error`() {
        val error = FoodInputValidator.validateQuantity(0.125, FoodUnit.KG)
        assertEquals("Jumlah maksimal 2 angka di belakang koma", error)
    }

    @Test
    fun `validateEntryDate - today or past returns valid`() {
        assertNull(FoodInputValidator.validateEntryDate(now, now))
        assertNull(FoodInputValidator.validateEntryDate(now - oneDayMillis, now))
    }

    @Test
    fun `validateEntryDate - future date returns error`() {
        val futureDate = now + (2 * oneDayMillis)
        val error = FoodInputValidator.validateEntryDate(futureDate, now)
        assertEquals("Tanggal masuk tidak boleh di masa depan", error)
    }

    @Test
    fun `validateExpiryDate - null returns valid`() {
        assertNull(FoodInputValidator.validateExpiryDate(null, now))
    }

    @Test
    fun `validateExpiryDate - same day or after entry date returns valid`() {
        assertNull(FoodInputValidator.validateExpiryDate(now, now))
        assertNull(FoodInputValidator.validateExpiryDate(now + oneDayMillis, now))
    }

    @Test
    fun `validateExpiryDate - before entry date returns error`() {
        val error = FoodInputValidator.validateExpiryDate(now - oneDayMillis, now)
        assertEquals("Tanggal kedaluwarsa tidak boleh lebih awal dari tanggal masuk", error)
    }

    @Test
    fun `validatePurchasePrice - null, zero, or positive returns valid`() {
        assertNull(FoodInputValidator.validatePurchasePrice(null))
        assertNull(FoodInputValidator.validatePurchasePrice(0L)) // Rp0 = Gratis
        assertNull(FoodInputValidator.validatePurchasePrice(15000L))
    }

    @Test
    fun `validatePurchasePrice - negative returns error`() {
        val error = FoodInputValidator.validatePurchasePrice(-100L)
        assertEquals("Harga pembelian tidak boleh negatif", error)
    }

    @Test
    fun `validateNotes - empty or under 150 chars returns valid`() {
        assertNull(FoodInputValidator.validateNotes(null))
        assertNull(FoodInputValidator.validateNotes(""))
        assertNull(FoodInputValidator.validateNotes("Catatan wajar"))
        assertNull(FoodInputValidator.validateNotes("A".repeat(150)))
    }

    @Test
    fun `validateNotes - over 150 chars returns error`() {
        val longNotes = "A".repeat(151)
        val error = FoodInputValidator.validateNotes(longNotes)
        assertNotNull(error)
        assertTrue(error!!.contains("Catatan maksimal 150 karakter"))
    }

    @Test
    fun `full validate - all valid fields returns isValid true`() {
        val result = FoodInputValidator.validate(
            name = "Apel Fuji",
            category = FoodCategory.FRUITS,
            quantity = 4.0,
            unit = FoodUnit.BUAH,
            storageLocation = StorageLocation.CHILLER,
            entryDate = now,
            expiryDate = now + (7 * oneDayMillis),
            purchasePrice = 20000L,
            notes = "Beli di supermarket",
            now = now
        )

        assertTrue(result.isValid)
        assertNull(result.nameError)
        assertNull(result.quantityError)
        assertNull(result.entryDateError)
        assertNull(result.expiryDateError)
        assertNull(result.purchasePriceError)
        assertNull(result.notesError)
    }

    @Test
    fun `full validate - free food (Rp0) is valid`() {
        val result = FoodInputValidator.validate(
            name = "Nasi Kotak Berkat",
            category = FoodCategory.COOKED_LEFTOVER,
            quantity = 1.0,
            unit = FoodUnit.PORSI,
            storageLocation = StorageLocation.ROOM_TEMP,
            entryDate = now,
            expiryDate = null,
            purchasePrice = 0L, // Rp0
            notes = "Dari acara syukuran",
            now = now
        )

        assertTrue(result.isValid)
        assertNull(result.purchasePriceError)
    }

    @Test
    fun `full validate - invalid fields populate respective errors`() {
        val result = FoodInputValidator.validate(
            name = "",
            category = FoodCategory.VEGETABLES,
            quantity = -2.0,
            unit = FoodUnit.IKAT,
            storageLocation = StorageLocation.CHILLER,
            entryDate = now + (2 * oneDayMillis), // future
            expiryDate = now - oneDayMillis, // before entry
            purchasePrice = -5000L, // negative
            notes = "A".repeat(160),
            now = now
        )

        assertFalse(result.isValid)
        assertNotNull(result.nameError)
        assertNotNull(result.quantityError)
        assertNotNull(result.entryDateError)
        assertNotNull(result.expiryDateError)
        assertNotNull(result.purchasePriceError)
        assertNotNull(result.notesError)
    }

    @Test
    fun `validateOpenedDate - not opened returns null regardless of date`() {
        assertNull(FoodInputValidator.validateOpenedDate(isOpened = false, openedDate = null, entryDate = now, now = now))
        assertNull(FoodInputValidator.validateOpenedDate(isOpened = false, openedDate = now + 10000L, entryDate = now, now = now))
    }

    @Test
    fun `validateOpenedDate - opened with null date returns error`() {
        val error = FoodInputValidator.validateOpenedDate(isOpened = true, openedDate = null, entryDate = now, now = now)
        assertEquals("Tanggal kemasan dibuka wajib diisi", error)
    }

    @Test
    fun `validateOpenedDate - opened date in future returns error`() {
        val future = now + (2 * oneDayMillis)
        val error = FoodInputValidator.validateOpenedDate(isOpened = true, openedDate = future, entryDate = now, now = now)
        assertEquals("Tanggal pembukaan tidak boleh di masa depan", error)
    }

    @Test
    fun `validateOpenedDate - opened date before entry date returns error`() {
        val entryDate = now
        val openedDate = now - (2 * oneDayMillis)
        val error = FoodInputValidator.validateOpenedDate(isOpened = true, openedDate = openedDate, entryDate = entryDate, now = now)
        assertEquals("Tanggal pembukaan tidak boleh lebih awal dari tanggal masuk", error)
    }

    @Test
    fun `validateOpenedDate - valid opened date returns null`() {
        val entryDate = now - (3 * oneDayMillis)
        val openedDate = now - oneDayMillis
        assertNull(FoodInputValidator.validateOpenedDate(isOpened = true, openedDate = openedDate, entryDate = entryDate, now = now))
        assertNull(FoodInputValidator.validateOpenedDate(isOpened = true, openedDate = entryDate, entryDate = entryDate, now = now))
    }

    @Test
    fun `validateOpenedExpiryDate - valid or null returns null`() {
        val openedDate = now
        assertNull(FoodInputValidator.validateOpenedExpiryDate(isOpened = false, openedExpiryDate = null, openedDate = openedDate))
        assertNull(FoodInputValidator.validateOpenedExpiryDate(isOpened = true, openedExpiryDate = null, openedDate = openedDate))
        assertNull(FoodInputValidator.validateOpenedExpiryDate(isOpened = true, openedExpiryDate = openedDate + oneDayMillis, openedDate = openedDate))
    }

    @Test
    fun `validateOpenedExpiryDate - before opened date returns error`() {
        val openedDate = now
        val openedExpiry = now - oneDayMillis
        val error = FoodInputValidator.validateOpenedExpiryDate(isOpened = true, openedExpiryDate = openedExpiry, openedDate = openedDate)
        assertEquals("Batas setelah dibuka tidak boleh lebih awal dari tanggal dibuka", error)
    }

    @Test
    fun `validateCustomLocation - not other location returns null`() {
        assertNull(FoodInputValidator.validateCustomLocation(StorageLocation.CHILLER, null))
        assertNull(FoodInputValidator.validateCustomLocation(StorageLocation.FREEZER, ""))
    }

    @Test
    fun `validateCustomLocation - other location with empty name returns error`() {
        assertEquals("Nama lokasi penyimpanan tidak boleh kosong", FoodInputValidator.validateCustomLocation(StorageLocation.OTHER, null))
        assertEquals("Nama lokasi penyimpanan tidak boleh kosong", FoodInputValidator.validateCustomLocation(StorageLocation.OTHER, ""))
        assertEquals("Nama lokasi penyimpanan tidak boleh kosong", FoodInputValidator.validateCustomLocation(StorageLocation.OTHER, "   "))
    }

    @Test
    fun `validateCustomLocation - length constraints`() {
        assertEquals("Nama lokasi penyimpanan minimal 2 karakter", FoodInputValidator.validateCustomLocation(StorageLocation.OTHER, "A"))
        assertEquals("Nama lokasi penyimpanan maksimal 50 karakter", FoodInputValidator.validateCustomLocation(StorageLocation.OTHER, "A".repeat(51)))
        assertNull(FoodInputValidator.validateCustomLocation(StorageLocation.OTHER, "Kulkas Dapur Bersama"))
    }

    @Test
    fun `validatePurchasePrice - upper limit check`() {
        assertNull(FoodInputValidator.validatePurchasePrice(1_000_000L))
        assertNull(FoodInputValidator.validatePurchasePrice(1_000_000_000L))
        assertEquals("Harga pembelian melebihi batas wajar (maks. Rp 1.000.000.000)", FoodInputValidator.validatePurchasePrice(1_000_000_001L))
    }
}
