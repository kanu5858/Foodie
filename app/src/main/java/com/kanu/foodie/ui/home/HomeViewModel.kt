package com.kanu.foodie.ui.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kanu.foodie.data.local.entity.RestaurantEntity
import com.kanu.foodie.data.local.entity.UserEntity
import com.kanu.foodie.data.repository.FoodieRepository
import com.kanu.foodie.data.repository.RealtimeCatalogRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

/** Immutable snapshot consumed by the home screen. */
@Immutable
data class HomeUiState(
    val user: UserEntity? = null,
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val restaurants: List<RestaurantEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: FoodieRepository,
    catalogRepository: RealtimeCatalogRepository
) : ViewModel() {
    private val _selectedCategory = MutableStateFlow("All")
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(true)
    private val _errorMessage = MutableStateFlow<String?>(null)

    val categories = listOf("All", "Pizza", "Fast Food", "Grill & BBQ", "Healthy", "Asian", "Desserts")

    private val userState: StateFlow<UserEntity?> = repository.getLastUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val realtimeRestaurantsState = catalogRepository.observeRestaurants()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val restaurantsState: StateFlow<List<RestaurantEntity>> = combine(
        _selectedCategory,
        _searchQuery,
        realtimeRestaurantsState
    ) { category, query, remoteRestaurants ->
        Triple(category, query, remoteRestaurants)
    }.flatMapLatest { (category, query, remoteRestaurants) ->
        // A populated cloud catalog is filtered locally; Room remains the empty/offline fallback.
        val results = if (remoteRestaurants.isNotEmpty()) {
            flowOf(
                remoteRestaurants.filter { restaurant ->
                    val matchesCategory = category == "All" ||
                        restaurant.category.equals(category, ignoreCase = true)
                    val normalizedQuery = query.trim()
                    val matchesQuery = normalizedQuery.isBlank() ||
                        restaurant.name.contains(normalizedQuery, ignoreCase = true) ||
                        restaurant.category.contains(normalizedQuery, ignoreCase = true)
                    matchesCategory && matchesQuery
                }
            )
        } else if (query.isNotBlank()) {
            repository.searchRestaurants(query.trim())
        } else {
            repository.getRestaurantsByCategory(category)
        }

        results
            .onStart {
                _isLoading.value = true
                _errorMessage.value = null
            }
            .onEach { _isLoading.value = false }
            .catch {
                // Keep implementation details out of UI state and avoid leaking stack traces.
                _errorMessage.value = "Unable to load restaurants. Please try again."
                _isLoading.value = false
                emit(emptyList())
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val contentState = combine(
        userState,
        _selectedCategory,
        _searchQuery,
        restaurantsState
    ) { user, category, query, restaurants ->
        HomeUiState(
            user = user,
            selectedCategory = category,
            searchQuery = query,
            restaurants = restaurants
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        contentState,
        _isLoading,
        _errorMessage
    ) { state, isLoading, errorMessage ->
        state.copy(isLoading = isLoading, errorMessage = errorMessage)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** Selecting a category exits search mode so the category takes effect immediately. */
    fun selectCategory(category: String) {
        if (category in categories) {
            _selectedCategory.value = category
            _searchQuery.value = ""
        }
    }

    /** Bounds user input before it reaches the repository query. */
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query.take(100)
    }
}

class HomeViewModelFactory(
    private val repository: FoodieRepository,
    private val catalogRepository: RealtimeCatalogRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository, catalogRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
