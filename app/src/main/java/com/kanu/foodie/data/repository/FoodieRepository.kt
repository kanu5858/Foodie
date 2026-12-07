package com.kanu.foodie.data.repository

import com.kanu.foodie.data.local.AppDatabase
import com.kanu.foodie.data.local.entity.GroupCartEntity
import com.kanu.foodie.data.local.entity.GroupCartItemEntity
import com.kanu.foodie.data.local.entity.MenuItemEntity
import com.kanu.foodie.data.local.entity.RestaurantEntity
import com.kanu.foodie.data.local.entity.ScheduledOrderEntity
import com.kanu.foodie.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data boundary used by ViewModels and navigation.
 * A Firebase-backed implementation can replace the Room implementation without changing UI code.
 */
// TODO: [FIREBASE_PORT] Add FirebaseFoodieRepositoryImpl when Firebase SDK and project configuration are available.

interface FoodieRepository {
    suspend fun saveUser(user: UserEntity): Long
    fun getLastUser(): Flow<UserEntity?>
    suspend fun getUserByAuthUid(authUid: String): UserEntity?
    fun getAllRestaurants(): Flow<List<RestaurantEntity>>
    fun getRestaurantsByCategory(category: String): Flow<List<RestaurantEntity>>
    fun searchRestaurants(query: String): Flow<List<RestaurantEntity>>
    fun getMenuItems(restaurantId: Long): Flow<List<MenuItemEntity>>
    fun getActiveGroupCart(): Flow<GroupCartEntity?>
    fun getCartItems(cartId: String): Flow<List<GroupCartItemEntity>>
    suspend fun createGroupCart(cartId: String, hostUserId: String)
    suspend fun addItemToGroupCart(
        cartId: String,
        userId: String,
        userName: String,
        itemName: String,
        price: Double,
        quantity: Int = 1
    )
    suspend fun updateCartItemQuantity(itemId: Long, quantity: Int)
    suspend fun deleteCartItem(itemId: Long)
    suspend fun clearGroupCart(cartId: String)
    fun getAllScheduledOrders(): Flow<List<ScheduledOrderEntity>>
    suspend fun addScheduledOrder(
        restaurantName: String,
        itemsSummary: String,
        totalPrice: Double,
        deliveryTime: String
    ): Long
    suspend fun cancelScheduledOrder(orderId: Long)
}

/** Room implementation keeps the app usable offline while the backend port remains swappable. */
class RoomFoodieRepository(private val database: AppDatabase) : FoodieRepository {
    override suspend fun saveUser(user: UserEntity): Long =
        database.userDao().insertUser(user)

    override fun getLastUser(): Flow<UserEntity?> =
        database.userDao().getLastUser()

    override suspend fun getUserByAuthUid(authUid: String): UserEntity? =
        database.userDao().getUserByAuthUid(authUid)

    override fun getAllRestaurants(): Flow<List<RestaurantEntity>> =
        database.restaurantDao().getAllRestaurants()

    override fun getRestaurantsByCategory(category: String): Flow<List<RestaurantEntity>> =
        if (category == "All" || category.isBlank()) {
            database.restaurantDao().getAllRestaurants()
        } else {
            database.restaurantDao().getRestaurantsByCategory(category)
        }

    override fun searchRestaurants(query: String): Flow<List<RestaurantEntity>> =
        database.restaurantDao().searchRestaurants(query)

    override fun getMenuItems(restaurantId: Long): Flow<List<MenuItemEntity>> =
        database.menuItemDao().getMenuItemsForRestaurant(restaurantId)

    override fun getActiveGroupCart(): Flow<GroupCartEntity?> =
        database.groupCartDao().getActiveGroupCart()

    override fun getCartItems(cartId: String): Flow<List<GroupCartItemEntity>> =
        database.groupCartDao().getCartItems(cartId)

    override suspend fun createGroupCart(cartId: String, hostUserId: String) {
        database.groupCartDao().createGroupCart(
            GroupCartEntity(id = cartId, hostUserId = hostUserId, status = "ACTIVE")
        )
    }

    override suspend fun addItemToGroupCart(
        cartId: String,
        userId: String,
        userName: String,
        itemName: String,
        price: Double,
        quantity: Int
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

    override suspend fun updateCartItemQuantity(itemId: Long, quantity: Int) {
        if (quantity <= 0) database.groupCartDao().deleteCartItem(itemId)
        else database.groupCartDao().updateQuantity(itemId, quantity)
    }

    override suspend fun deleteCartItem(itemId: Long) {
        database.groupCartDao().deleteCartItem(itemId)
    }

    override suspend fun clearGroupCart(cartId: String) {
        database.groupCartDao().clearCart(cartId)
    }

    override fun getAllScheduledOrders(): Flow<List<ScheduledOrderEntity>> =
        database.scheduledOrderDao().getAllScheduledOrders()

    override suspend fun addScheduledOrder(
        restaurantName: String,
        itemsSummary: String,
        totalPrice: Double,
        deliveryTime: String
    ): Long = database.scheduledOrderDao().insertScheduledOrder(
        ScheduledOrderEntity(
            restaurantName = restaurantName,
            itemsSummary = itemsSummary,
            totalPrice = totalPrice,
            deliveryTime = deliveryTime,
            status = "SCHEDULED"
        )
    )

    override suspend fun cancelScheduledOrder(orderId: Long) {
        database.scheduledOrderDao().deleteScheduledOrder(orderId)
    }
}
