package com.sisasayang.app.domain.model

enum class ExpiryStatusFilter(val displayName: String) {
    ALL("Semua"),
    EXPIRING_SOON("Segera kedaluwarsa"),
    EXPIRED("Kedaluwarsa"),
    SAFE("Aman");

    companion object {
        fun fromString(value: String): ExpiryStatusFilter {
            return entries.find { it.name.equals(value, ignoreCase = true) }
                ?: entries.find { it.displayName.equals(value, ignoreCase = true) }
                ?: ALL
        }
    }
}

enum class InventorySortOption(val displayName: String) {
    EXPIRY_PRIORITY("Prioritas kedaluwarsa"),
    EXPIRY_DATE("Tanggal kedaluwarsa"),
    NAME_ASC("Nama A–Z"),
    NAME_DESC("Nama Z–A");

    companion object {
        fun fromString(value: String): InventorySortOption {
            return entries.find { it.name.equals(value, ignoreCase = true) }
                ?: entries.find { it.displayName.equals(value, ignoreCase = true) }
                ?: EXPIRY_PRIORITY
        }
    }
}
