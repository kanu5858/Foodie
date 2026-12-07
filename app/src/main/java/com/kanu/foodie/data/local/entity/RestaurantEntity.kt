package com.kanu.foodie.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val category: String,
    val rating: Double,
    val deliveryTime: String,
    val deliveryFee: Double,
    val imageUrl: String,
    val description: String,
    val isPopular: Boolean = false
)
