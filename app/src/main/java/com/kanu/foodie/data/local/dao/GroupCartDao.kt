package com.kanu.foodie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.kanu.foodie.data.local.entity.GroupCartEntity
import com.kanu.foodie.data.local.entity.GroupCartItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupCartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createGroupCart(cart: GroupCartEntity)

    @Query("SELECT * FROM group_carts WHERE id = :cartId LIMIT 1")
    fun getGroupCart(cartId: String): Flow<GroupCartEntity?>

    @Query("SELECT * FROM group_carts WHERE status = 'ACTIVE' LIMIT 1")
    fun getActiveGroupCart(): Flow<GroupCartEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: GroupCartItemEntity)

    @Query("SELECT * FROM group_cart_items WHERE cartId = :cartId")
    fun getCartItems(cartId: String): Flow<List<GroupCartItemEntity>>

    @Query("UPDATE group_cart_items SET quantity = :quantity WHERE id = :itemId")
    suspend fun updateQuantity(itemId: Long, quantity: Int)

    @Query("DELETE FROM group_cart_items WHERE id = :itemId")
    suspend fun deleteCartItem(itemId: Long)

    @Query("DELETE FROM group_cart_items WHERE cartId = :cartId")
    suspend fun clearCart(cartId: String)

    @Query("UPDATE group_carts SET status = :status WHERE id = :cartId")
    suspend fun updateCartStatus(cartId: String, status: String)
}
