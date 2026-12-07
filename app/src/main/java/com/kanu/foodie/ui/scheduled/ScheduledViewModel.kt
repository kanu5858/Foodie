package com.kanu.foodie.ui.scheduled

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kanu.foodie.data.local.entity.ScheduledOrderEntity
import com.kanu.foodie.data.repository.FoodieRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScheduledViewModel(private val repository: FoodieRepository) : ViewModel() {

    val scheduledOrders: StateFlow<List<ScheduledOrderEntity>> = repository.getAllScheduledOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createScheduledOrder(
        restaurantName: String,
        itemsSummary: String,
        totalPrice: Double,
        deliveryTime: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.addScheduledOrder(
                restaurantName = restaurantName,
                itemsSummary = itemsSummary,
                totalPrice = totalPrice,
                deliveryTime = deliveryTime
            )
            onComplete()
        }
    }

    fun cancelOrder(orderId: Long) {
        viewModelScope.launch {
            repository.cancelScheduledOrder(orderId)
        }
    }
}

class ScheduledViewModelFactory(private val repository: FoodieRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScheduledViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScheduledViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
