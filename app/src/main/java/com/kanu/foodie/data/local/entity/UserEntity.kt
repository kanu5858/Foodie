package com.kanu.foodie.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val authUid: String = "",
    val name: String,
    val address: String = "",
    val country: String,
    val zipCode: String,
    val email: String,
    val sex: String,
    val languages: String,
    val about: String = ""
)
