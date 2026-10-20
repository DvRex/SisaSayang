package com.sisasayang.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sisasayang.app.domain.model.FoodCategory
import com.sisasayang.app.domain.model.FoodItem
import com.sisasayang.app.domain.model.FoodUnit
import com.sisasayang.app.domain.model.StorageLocation

@Entity(
    tableName = "foods",
    indices = [
        Index(value = ["is_archived"]),
        Index(value = ["storage_location"]),
        Index(value = ["expiry_date"]),
        Index(value = ["custom_storage_location"])
    ]
)
data class FoodEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "initial_quantity")
    val initialQuantity: Double,

    @ColumnInfo(name = "quantity")
    val quantity: Double,

    @ColumnInfo(name = "unit")
    val unit: String,

    @ColumnInfo(name = "storage_location")
    val storageLocation: String,

    @ColumnInfo(name = "entry_date")
    val entryDate: Long,

    @ColumnInfo(name = "expiry_date")
    val expiryDate: Long? = null,

    @ColumnInfo(name = "purchase_price")
    val purchasePrice: Long? = null,

    @ColumnInfo(name = "allocated_price", defaultValue = "0")
    val allocatedPrice: Long = 0L,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "is_archived", defaultValue = "0")
    val isArchived: Boolean = false,

    @ColumnInfo(name = "is_opened", defaultValue = "0")
    val isOpened: Boolean = false,

    @ColumnInfo(name = "opened_date")
    val openedDate: Long? = null,

    @ColumnInfo(name = "opened_expiry_date")
    val openedExpiryDate: Long? = null,

    @ColumnInfo(name = "custom_storage_location")
    val customLocation: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

fun FoodEntity.toDomain(): FoodItem = FoodItem(
    id = id,
    name = name,
    category = FoodCategory.fromString(category),
    initialQuantity = initialQuantity,
    quantity = quantity,
    unit = FoodUnit.fromString(unit),
    storageLocation = StorageLocation.fromString(storageLocation),
    entryDate = entryDate,
    expiryDate = expiryDate,
    purchasePrice = purchasePrice,
    allocatedPrice = allocatedPrice,
    notes = notes,
    isArchived = isArchived,
    isOpened = isOpened,
    openedDate = openedDate,
    openedExpiryDate = openedExpiryDate,
    customLocation = customLocation,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun FoodItem.toEntity(): FoodEntity = FoodEntity(
    id = id,
    name = name.trim(),
    category = category.name,
    initialQuantity = initialQuantity,
    quantity = quantity,
    unit = unit.name,
    storageLocation = storageLocation.name,
    entryDate = entryDate,
    expiryDate = expiryDate,
    purchasePrice = purchasePrice,
    allocatedPrice = allocatedPrice,
    notes = notes?.trim()?.ifBlank { null },
    isArchived = isArchived,
    isOpened = isOpened,
    openedDate = openedDate,
    openedExpiryDate = openedExpiryDate,
    customLocation = customLocation?.trim()?.ifBlank { null },
    createdAt = createdAt,
    updatedAt = updatedAt
)
