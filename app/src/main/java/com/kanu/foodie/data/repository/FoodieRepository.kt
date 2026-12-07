package com.kanu.foodie.data.repository

import com.kanu.foodie.data.local.AppDatabase
import com.kanu.foodie.data.local.entity.GroupCartEntity
import com.kanu.foodie.data.local.entity.GroupCartItemEntity
import com.kanu.foodie.data.local.entity.MenuItemEntity
import com.kanu.foodie.data.local.entity.RestaurantEntity
import com.kanu.foodie.data.local.entity.ScheduledOrderEntity
import com.kanu.foodie.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class FoodieRepository(private val database: AppDatabase) {

    // User Operations
    suspend fun saveUser(user: UserEntity): Long {
        return database.userDao().insertUser(user)
    }

    fun getLastUser(): Flow<UserEntity?> {
        return database.userDao().getLastUser()
    }

    // Restaurant & Menu Operations
    fun getAllRestaurants(): Flow<List<RestaurantEntity>> {
        return database.restaurantDao().getAllRestaurants()
    }

    fun getRestaurantsByCategory(category: String): Flow<List<RestaurantEntity>> {
        return if (category == "All" || category.isBlank()) {
            database.restaurantDao().getAllRestaurants()
        } else {
            database.restaurantDao().getRestaurantsByCategory(category)
        }
    }

    fun searchRestaurants(query: String): Flow<List<RestaurantEntity>> {
        return database.restaurantDao().searchRestaurants(query)
    }

    fun getMenuItems(restaurantId: Long): Flow<List<MenuItemEntity>> {
        return database.menuItemDao().getMenuItemsForRestaurant(restaurantId)
    }

    // Group Cart & Bill Splitting Operations
    fun getActiveGroupCart(): Flow<GroupCartEntity?> {
        return database.groupCartDao().getActiveGroupCart()
    }

    fun getCartItems(cartId: String): Flow<List<GroupCartItemEntity>> {
        return database.groupCartDao().getCartItems(cartId)
    }

    suspend fun createGroupCart(cartId: String, hostUserId: String) {
        database.groupCartDao().createGroupCart(
            GroupCartEntity(id = cartId, hostUserId = hostUserId, status = "ACTIVE")
        )
    }

    suspend fun addItemToGroupCart(
        cartId: String,
        userId: String,
        userName: String,
        itemName: String,
        price: Double,
        quantity: Int = 1
    ) {
        database.groupCartDao().insertCartItem(
            GroupCartItemEntity(
                cartId = cartId,
                userId = userId,
                userName = userName,
                itemName = itemName,
                price = price,
                quantity = quantity
            )
        )
    }

    suspend fun updateCartItemQuantity(itemId: Long, quantity: Int) {
        if (quantity <= 0) {
            database.groupCartDao().deleteCartItem(itemId)
        } else {
            database.groupCartDao().updateQuantity(itemId, quantity)
        }
    }

    suspend fun deleteCartItem(itemId: Long) {
        database.groupCartDao().deleteCartItem(itemId)
    }

    suspend fun clearGroupCart(cartId: String) {
        database.groupCartDao().clearCart(cartId)
    }

    // Scheduled Orders
    fun getAllScheduledOrders(): Flow<List<ScheduledOrderEntity>> {
        return database.scheduledOrderDao().getAllScheduledOrders()
    }

    suspend fun addScheduledOrder(
        restaurantName: String,
        itemsSummary: String,
        totalPrice: Double,
        deliveryTime: String
    ): Long {
        return database.scheduledOrderDao().insertScheduledOrder(
            ScheduledOrderEntity(
                restaurantName = restaurantName,
                itemsSummary = itemsSummary,
                totalPrice = totalPrice,
                deliveryTime = deliveryTime,
                status = "SCHEDULED"
            )
        )
    }

    suspend fun cancelScheduledOrder(orderId: Long) {
        database.scheduledOrderDao().deleteScheduledOrder(orderId)
    }
}
