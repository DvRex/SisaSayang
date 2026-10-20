package com.sisasayang.app.domain.model

enum class FoodCategory(val displayName: String) {
    VEGETABLES("Sayuran"),
    FRUITS("Buah-buahan"),
    FRESH_PROTEIN("Protein Segar"),
    PROCESSED_FOOD("Makanan Olahan/Kemasan"),
    STAPLE_SEASONING("Bahan Pokok & Bumbu"),
    DAIRY("Produk Susu & Olahan"),
    COOKED_LEFTOVER("Makanan Matang/Sisa Masak");

    companion object {
        fun fromString(value: String): FoodCategory {
            return entries.find { it.name.equals(value, ignoreCase = true) }
                ?: entries.find { it.displayName.equals(value, ignoreCase = true) }
                ?: VEGETABLES
        }
    }
}
