package com.kanu.foodie.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kanu.foodie.data.local.entity.GroupCartEntity
import com.kanu.foodie.data.local.entity.GroupCartItemEntity
import com.kanu.foodie.data.repository.FoodieRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UserSubtotal(
    val userId: String,
    val userName: String,
    val items: List<GroupCartItemEntity>,
    val subtotal: Double
)

data class GroupCartUiState(
    val cartId: String = "FOODIE-8921",
    val cartStatus: String = "ACTIVE",
    val cartItems: List<GroupCartItemEntity> = emptyList(),
    val userSubtotals: List<UserSubtotal> = emptyList(),
    val subtotal: Double = 0.0,
    val deliveryFee: Double = 2.49,
    val serviceTax: Double = 1.99,
    val grandTotal: Double = 0.0,
    val activeUserProfile: Pair<String, String> = Pair("flores123", "Flores (Host)") // userId to userName
)

class GroupCartViewModel(private val repository: FoodieRepository) : ViewModel() {

    private val cartIdFlow = MutableStateFlow("FOODIE-8921")
    private val activeUserFlow = MutableStateFlow(Pair("flores123", "Flores (Host)"))

    val availableSimulatedUsers = listOf(
        Pair("flores123", "Flores (Host)"),
        Pair("john_doe", "John"),
        Pair("alex_m", "Alex"),
        Pair("sarah_k", "Sarah")
    )

    val groupCartState: StateFlow<GroupCartEntity?> = cartIdFlow
        .flatMapLatest { id -> repository.getActiveGroupCart() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val cartItemsState: StateFlow<List<GroupCartItemEntity>> = cartIdFlow
        .flatMapLatest { id -> repository.getCartItems(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<GroupCartUiState> = combine(
        cartIdFlow,
        groupCartState,
        cartItemsState,
        activeUserFlow
    ) { cartId, cart, items, activeUser ->
        val userGroups = items.groupBy { Pair(it.userId, it.userName) }
        val userSubtotals = userGroups.map { (userKey, itemList) ->
            val sum = itemList.sumOf { it.price * it.quantity }
            UserSubtotal(
                userId = userKey.first,
                userName = userKey.second,
                items = itemList,
                subtotal = sum
            )
        }

        val itemsSubtotal = items.sumOf { it.price * it.quantity }
        val deliveryFee = if (items.isEmpty()) 0.0 else 2.49
        val tax = if (items.isEmpty()) 0.0 else itemsSubtotal * 0.08
        val grandTotal = itemsSubtotal + deliveryFee + tax

        GroupCartUiState(
            cartId = cartId,
            cartStatus = cart?.status ?: "ACTIVE",
            cartItems = items,
            userSubtotals = userSubtotals,
            subtotal = itemsSubtotal,
            deliveryFee = deliveryFee,
            serviceTax = tax,
            grandTotal = grandTotal,
            activeUserProfile = activeUser
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GroupCartUiState())

    fun setActiveUser(user: Pair<String, String>) {
        activeUserFlow.value = user
    }

    fun addItemAsActiveUser(itemName: String, price: Double) {
        val (userId, userName) = activeUserFlow.value
        viewModelScope.launch {
            repository.addItemToGroupCart(
                cartId = cartIdFlow.value,
                userId = userId,
                userName = userName,
                itemName = itemName,
                price = price,
                quantity = 1
            )
        }
    }

    fun updateQuantity(itemId: Long, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartItemQuantity(itemId, quantity)
        }
    }

    fun deleteItem(itemId: Long) {
        viewModelScope.launch {
            repository.deleteCartItem(itemId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearGroupCart(cartIdFlow.value)
        }
    }
}

class GroupCartViewModelFactory(private val repository: FoodieRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GroupCartViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GroupCartViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
