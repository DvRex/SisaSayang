package com.sisasayang.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sisasayang.app.domain.model.FoodAction
import com.sisasayang.app.domain.model.FoodActionType
import com.sisasayang.app.domain.model.FoodUnit

@Entity(
    tableName = "food_actions",
    foreignKeys = [
        ForeignKey(
            entity = FoodEntity::class,
            parentColumns = ["id"],
            childColumns = ["food_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["food_id"]),
        Index(value = ["action_type"]),
        Index(value = ["timestamp"])
    ]
)
data class FoodActionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "food_id")
    val foodId: Long? = null,

    @ColumnInfo(name = "food_name")
    val foodName: String,

    @ColumnInfo(name = "action_type")
    val actionType: String,

    @ColumnInfo(name = "quantity")
    val quantity: Double,

    @ColumnInfo(name = "unit")
    val unit: String,

    @ColumnInfo(name = "financial_value")
    val financialValue: Long? = null,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis()
)

fun FoodActionEntity.toDomain(): FoodAction = FoodAction(
    id = id,
    foodId = foodId,
    foodName = foodName,
    actionType = FoodActionType.fromString(actionType),
    quantity = quantity,
    unit = FoodUnit.fromString(unit),
    financialValue = financialValue,
    notes = notes,
    timestamp = timestamp
)

fun FoodAction.toEntity(): FoodActionEntity = FoodActionEntity(
    id = id,
    foodId = foodId,
    foodName = foodName,
    actionType = actionType.name,
    quantity = quantity,
    unit = unit.name,
    financialValue = financialValue,
    notes = notes,
    timestamp = timestamp
)
