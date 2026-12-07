package com.kanu.foodie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kanu.foodie.data.local.entity.ScheduledOrderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduledOrderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduledOrder(order: ScheduledOrderEntity): Long

    @Query("SELECT * FROM scheduled_orders ORDER BY id DESC")
    fun getAllScheduledOrders(): Flow<List<ScheduledOrderEntity>>

    @Query("UPDATE scheduled_orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: Long, status: String)

    @Query("DELETE FROM scheduled_orders WHERE id = :id")
    suspend fun deleteScheduledOrder(id: Long)
}
