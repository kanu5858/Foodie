package com.kanu.foodie.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "group_carts")
data class GroupCartEntity(
    @PrimaryKey
    val id: String, // e.g. "FOODIE-8921"
    val hostUserId: String,
    val status: String = "ACTIVE" // ACTIVE, LOCKED, ORDERED
)
