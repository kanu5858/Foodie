package com.kanu.foodie.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey
    val id: Long,
    val restaurantId: Long,
    val name: String,
    val price: Double,
    val description: String,
    val category: String,
    val calories: Int,
    val imageUrl: String
)
