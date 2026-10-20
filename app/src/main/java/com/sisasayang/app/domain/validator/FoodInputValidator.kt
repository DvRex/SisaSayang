package com.sisasayang.app.domain.validator

import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.StorageLocation
import java.util.Calendar

data class FoodFormValidationResult(
    val nameError: String? = null,
    val quantityError: String? = null,
    val entryDateError: String? = null,
    val expiryDateError: String? = null,
    val purchasePriceError: String? = null,
    val notesError: String? = null,
    val openedDateError: String? = null,
    val openedExpiryDateError: String? = null,
    val customLocationError: String? = null
) {
    val isValid: Boolean
        get() = nameError == null &&
                quantityError == null &&
                entryDateError == null &&
                expiryDateError == null &&
                purchasePriceError == null &&
                notesError == null &&
                openedDateError == null &&
                openedExpiryDateError == null &&
                customLocationError == null
}

object FoodInputValidator {

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return "Nama makanan tidak boleh kosong"
        }
        if (trimmed.length < 2) {
            return "Nama makanan minimal 2 karakter"
        }
        if (trimmed.length > 50) {
            return "Nama makanan maksimal 50 karakter"
        }
        return null
    }

    fun validateQuantity(quantity: Double?, unit: FoodUnit): String? {
        if (quantity == null || quantity <= 0.0) {
            return "Jumlah harus lebih besar dari 0"
        }
        if (!unit.isDecimalAllowed && quantity % 1.0 != 0.0) {
            return "Satuan ${unit.displayName} harus berupa bilangan bulat"
        }
        // Check decimal places (max 2 decimal places)
        val decimalPart = quantity.toString().substringAfter('.', "")
        if (decimalPart.length > 2 && decimalPart.take(3) != "000") {
            val rounded = Math.round(quantity * 100.0) / 100.0
            if (Math.abs(rounded - quantity) > 0.0001) {
                return "Jumlah maksimal 2 angka di belakang koma"
            }
        }
        return null
    }

    fun validateEntryDate(entryDate: Long, now: Long = System.currentTimeMillis()): String? {
        // Allow up to the end of today (23:59:59.999)
        val calendar = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        if (entryDate > calendar.timeInMillis) {
            return "Tanggal masuk tidak boleh di masa depan"
        }
        return null
    }

    fun validateExpiryDate(expiryDate: Long?, entryDate: Long): String? {
        if (expiryDate == null) return null

        val entryCal = Calendar.getInstance().apply {
            timeInMillis = entryDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val expiryCal = Calendar.getInstance().apply {
            timeInMillis = expiryDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (expiryCal.timeInMillis < entryCal.timeInMillis) {
            return "Tanggal kedaluwarsa tidak boleh lebih awal dari tanggal masuk"
        }
        return null
    }

    fun validateOpenedDate(
        isOpened: Boolean,
        openedDate: Long?,
        entryDate: Long,
        now: Long = System.currentTimeMillis()
    ): String? {
        if (!isOpened) return null
        if (openedDate == null) {
            return "Tanggal kemasan dibuka wajib diisi"
        }

        // Must not be in the future (end of today)
        val nowCal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        if (openedDate > nowCal.timeInMillis) {
            return "Tanggal pembukaan tidak boleh di masa depan"
        }

        // Must not be before entryDate (start of entryDate day)
        val entryCal = Calendar.getInstance().apply {
            timeInMillis = entryDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val openedCal = Calendar.getInstance().apply {
            timeInMillis = openedDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (openedCal.timeInMillis < entryCal.timeInMillis) {
            return "Tanggal pembukaan tidak boleh lebih awal dari tanggal masuk"
        }

        return null
    }

    fun validateOpenedExpiryDate(
        isOpened: Boolean,
        openedExpiryDate: Long?,
        openedDate: Long?
    ): String? {
        if (!isOpened || openedExpiryDate == null) return null
        if (openedDate == null) return null

        val openedCal = Calendar.getInstance().apply {
            timeInMillis = openedDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val openedExpiryCal = Calendar.getInstance().apply {
            timeInMillis = openedExpiryDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (openedExpiryCal.timeInMillis < openedCal.timeInMillis) {
            return "Batas setelah dibuka tidak boleh lebih awal dari tanggal dibuka"
        }

        return null
    }

    fun validateCustomLocation(
        storageLocation: StorageLocation,
        customLocation: String?
    ): String? {
        if (storageLocation != StorageLocation.OTHER) return null
        val trimmed = customLocation?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            return "Nama lokasi penyimpanan tidak boleh kosong"
        }
        if (trimmed.length < 2) {
            return "Nama lokasi penyimpanan minimal 2 karakter"
        }
        if (trimmed.length > 50) {
            return "Nama lokasi penyimpanan maksimal 50 karakter"
        }
        return null
    }

    fun validatePurchasePrice(price: Long?): String? {
        if (price == null) return null
        if (price < 0L) {
            return "Harga pembelian tidak boleh negatif"
        }
        if (price > 1_000_000_000L) {
            return "Harga pembelian melebihi batas wajar (maks. Rp 1.000.000.000)"
        }
        return null
    }

    fun validateNotes(notes: String?): String? {
        if (notes.isNullOrBlank()) return null
        if (notes.length > 150) {
            return "Catatan maksimal 150 karakter (saat ini ${notes.length} karakter)"
        }
        return null
    }

    fun validate(
        name: String,
        category: FoodCategory,
        quantity: Double?,
        unit: FoodUnit,
        storageLocation: StorageLocation,
        entryDate: Long,
        expiryDate: Long?,
        purchasePrice: Long?,
        notes: String?,
        isOpened: Boolean = false,
        openedDate: Long? = null,
        openedExpiryDate: Long? = null,
        customLocation: String? = null,
        now: Long = System.currentTimeMillis()
    ): FoodFormValidationResult {
        return FoodFormValidationResult(
            nameError = validateName(name),
            quantityError = validateQuantity(quantity, unit),
            entryDateError = validateEntryDate(entryDate, now),
            expiryDateError = validateExpiryDate(expiryDate, entryDate),
            purchasePriceError = validatePurchasePrice(purchasePrice),
            notesError = validateNotes(notes),
            openedDateError = validateOpenedDate(isOpened, openedDate, entryDate, now),
            openedExpiryDateError = validateOpenedExpiryDate(isOpened, openedExpiryDate, openedDate),
            customLocationError = validateCustomLocation(storageLocation, customLocation)
        )
    }
}
