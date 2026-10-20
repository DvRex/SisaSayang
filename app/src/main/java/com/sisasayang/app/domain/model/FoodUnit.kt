package com.sisasayang.app.domain.model

enum class FoodUnit(val displayName: String, val isDecimalAllowed: Boolean) {
    BUTIR("butir", false),
    BUAH("buah", false),
    IKAT("ikat", false),
    BUNGKUS("bungkus", false),
    KG("kg", true),
    GRAM("gram", true),
    LITER("liter", true),
    ML("ml", true),
    PORSI("porsi", false);

    companion object {
        fun fromString(value: String): FoodUnit {
            return entries.find { it.name.equals(value, ignoreCase = true) }
                ?: entries.find { it.displayName.equals(value, ignoreCase = true) }
                ?: BUAH
        }
    }
}
