package com.kanu.foodie.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kanu.foodie.data.local.entity.RestaurantEntity
import com.kanu.foodie.data.local.entity.UserEntity
import com.kanu.foodie.data.repository.FoodieRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeUiState(
    val user: UserEntity? = null,
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val restaurants: List<RestaurantEntity> = emptyList(),
    val popularRestaurants: List<RestaurantEntity> = emptyList(),
    val isLoading: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repository: FoodieRepository) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val categories = listOf("All", "Pizza", "Fast Food", "Grill & BBQ", "Healthy", "Asian", "Desserts")

    val userState: StateFlow<UserEntity?> = repository.getLastUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val restaurantsState: StateFlow<List<RestaurantEntity>> = combine(
        _selectedCategory,
        _searchQuery
    ) { category, query ->
        Pair(category, query)
    }.flatMapLatest { (category, query) ->
        if (query.isNotBlank()) {
            repository.searchRestaurants(query)
        } else {
            repository.getRestaurantsByCategory(category)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
}

class HomeViewModelFactory(private val repository: FoodieRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
