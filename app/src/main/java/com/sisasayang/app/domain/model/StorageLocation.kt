package com.sisasayang.app.domain.model

enum class StorageLocation(val displayName: String) {
    CHILLER("Kulkas Bawah"),
    FREEZER("Freezer"),
    ROOM_TEMP("Suhu Ruang"),
    AIRTIGHT_CONTAINER("Wadah Kedap Udara"),
    OTHER("Lokasi Lainnya...");

    val isCustom: Boolean
        get() = this == OTHER

    companion object {
        fun fromString(value: String): StorageLocation {
            return entries.find { it.name.equals(value, ignoreCase = true) }
                ?: entries.find { it.displayName.equals(value, ignoreCase = true) }
                ?: CHILLER
        }
    }
}
