package com.sisasayang.app.domain.model

import java.text.NumberFormat
import java.util.Locale

data class FoodItem(
    val id: Long = 0L,
    val name: String,
    val category: FoodCategory,
    val initialQuantity: Double,
    val quantity: Double,
    val unit: FoodUnit,
    val storageLocation: StorageLocation,
    val entryDate: Long,
    val expiryDate: Long? = null,
    val purchasePrice: Long? = null,
    val allocatedPrice: Long = 0L,
    val notes: String? = null,
    val isArchived: Boolean = false,
    val isOpened: Boolean = false,
    val openedDate: Long? = null,
    val openedExpiryDate: Long? = null,
    val customLocation: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val displayLocation: String
        get() = if (storageLocation == StorageLocation.OTHER && !customLocation.isNullOrBlank()) {
            customLocation
        } else {
            storageLocation.displayName
        }

    val formattedQuantity: String
        get() {
            val qtyStr = if (quantity % 1.0 == 0.0) {
                quantity.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", quantity).trimEnd('0').trimEnd('.')
            }
            return "$qtyStr ${unit.displayName}"
        }

    val formattedPrice: String
        get() {
            return when (purchasePrice) {
                null -> "Tidak dicatat"
                0L -> "Gratis (Rp 0)"
                else -> {
                    val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
                    "Rp ${format.format(purchasePrice)}"
                }
            }
        }
}
