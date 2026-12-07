package com.kanu.foodie.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scheduled_orders")
data class ScheduledOrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val restaurantName: String,
    val itemsSummary: String,
    val totalPrice: Double,
    val deliveryTime: String,
    val status: String = "SCHEDULED" // SCHEDULED, DELIVERED, CANCELLED
)
