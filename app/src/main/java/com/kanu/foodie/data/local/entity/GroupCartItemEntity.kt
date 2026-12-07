package com.kanu.foodie.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "group_cart_items")
data class GroupCartItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cartId: String,
    val userId: String,
    val userName: String,
    val itemName: String,
    val price: Double,
    val quantity: Int
)
