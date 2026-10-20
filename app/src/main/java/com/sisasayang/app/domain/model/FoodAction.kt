package com.sisasayang.app.domain.model

import java.text.NumberFormat
import java.util.Locale

/**
 * Domain representation of actions performed on food inventory items.
 * Supported action types follow the SisaSayang PRD specifications:
 * - CONSUMED: Food consumed directly/normally
 * - WASTED: Food spoiled or discarded
 * - DONATED: Food given to friends/roommates
 * - RESCUED: Food cooked and saved via a Rescue Meal recipe
 */
enum class FoodActionType(val displayName: String) {
    CONSUMED("Dikonsumsi"),
    WASTED("Dibuang"),
    DONATED("Didonasikan"),
    RESCUED("Penyelamatan Resep");

    val isPositiveImpact: Boolean
        get() = this == CONSUMED || this == RESCUED || this == DONATED

    companion object {
        fun fromString(value: String): FoodActionType {
            val normalized = value.trim().uppercase()
            return when {
                normalized in listOf("DONATED", "DONASI", "DIDONASIKAN", "DONASIKAN") -> DONATED
                normalized in listOf("WASTED", "BUANG", "DIBUANG") -> WASTED
                normalized in listOf("RESCUED", "RESEP", "PENYELAMATAN RESEP", "RESEP PENYELAMAT") -> RESCUED
                normalized in listOf("CONSUMED", "KONSUMSI", "DIKONSUMSI") -> CONSUMED
                else -> entries.find { it.name.equals(value, ignoreCase = true) }
                    ?: entries.find { it.displayName.equals(value, ignoreCase = true) }
                    ?: CONSUMED
            }
        }
    }
}

data class FoodAction(
    val id: Long = 0L,
    val foodId: Long? = null,
    val foodName: String,
    val actionType: FoodActionType,
    val quantity: Double,
    val unit: FoodUnit,
    val financialValue: Long? = null,
    val notes: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    val formattedQuantity: String
        get() {
            val qtyStr = if (quantity % 1.0 == 0.0) {
                quantity.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", quantity).trimEnd('0').trimEnd('.')
            }
            return "$qtyStr ${unit.displayName}"
        }

    val formattedFinancialValue: String
        get() = when (financialValue) {
            null -> "Tidak dihitung"
            0L -> "Rp 0"
            else -> {
                val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
                "Rp ${format.format(financialValue)}"
            }
        }
}
