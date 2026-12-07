package com.kanu.foodie.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kanu.foodie.data.local.entity.RestaurantEntity
import com.kanu.foodie.data.repository.AuthRepository
import com.kanu.foodie.data.repository.FoodieRepository
import com.kanu.foodie.data.repository.RealtimeCatalogRepository
import com.kanu.foodie.ui.cart.GroupCartScreen
import com.kanu.foodie.ui.cart.GroupCartViewModel
import com.kanu.foodie.ui.cart.GroupCartViewModelFactory
import com.kanu.foodie.ui.home.HomeScreen
import com.kanu.foodie.ui.home.HomeViewModel
import com.kanu.foodie.ui.home.HomeViewModelFactory
import com.kanu.foodie.ui.menu.RestaurantMenuScreen
import com.kanu.foodie.ui.profile.ProfileScreen
import com.kanu.foodie.ui.registration.RegistrationScreen
import com.kanu.foodie.ui.registration.RegistrationViewModel
import com.kanu.foodie.ui.registration.RegistrationViewModelFactory
import com.kanu.foodie.ui.scheduled.ScheduledScreen
import com.kanu.foodie.ui.scheduled.ScheduledViewModel
import com.kanu.foodie.ui.scheduled.ScheduledViewModelFactory
import com.kanu.foodie.ui.theme.FoodiePrimary
import com.kanu.foodie.ui.tracking.TrackingScreen
import com.kanu.foodie.ui.tracking.TrackingViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Registration : Screen("registration", "Register", Icons.Default.AppRegistration)
    object MainDashboard : Screen("main_dashboard", "Home", Icons.Default.Home)
    object HomeTab : Screen("home_tab", "Home", Icons.Default.Home)
    object GroupCartTab : Screen("group_cart_tab", "Group Cart", Icons.Default.Group)
    object TrackingTab : Screen("tracking_tab", "Track", Icons.Default.Moped)
    object ScheduledTab : Screen("scheduled_tab", "Schedule", Icons.Default.CalendarMonth)
    object ProfileTab : Screen("profile_tab", "Profile", Icons.Default.Person)
}

@Composable
fun RootNavGraph(
    repository: FoodieRepository,
    authRepository: AuthRepository,
    catalogRepository: RealtimeCatalogRepository,
    navController: NavHostController = rememberNavController()
) {
    // Firebase Auth persists the signed-in session; local profile presence is not authentication.
    val startDestination = remember(authRepository.currentUserId) {
        if (authRepository.currentUserId != null) {
            Screen.MainDashboard.route
        } else {
            Screen.Registration.route
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Registration.route) {
            val regViewModel: RegistrationViewModel = viewModel(
                factory = RegistrationViewModelFactory(repository, authRepository)
            )
            RegistrationScreen(
                viewModel = regViewModel,
                onNavigateToDashboard = {
                    navController.navigate(Screen.MainDashboard.route) {
                        popUpTo(Screen.Registration.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.MainDashboard.route) {
            MainDashboardContainer(
                repository = repository,
                catalogRepository = catalogRepository,
                onNavigateToRegistration = {
                    navController.navigate(Screen.Registration.route)
                }
            )
        }
    }
}

@Composable
fun MainDashboardContainer(
    repository: FoodieRepository,
    catalogRepository: RealtimeCatalogRepository,
    onNavigateToRegistration: () -> Unit
) {
    val dashboardNavController = rememberNavController()
    var selectedRestaurantForMenu by remember { mutableStateOf<RestaurantEntity?>(null) }

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(repository, catalogRepository)
    )
    val groupCartViewModel: GroupCartViewModel = viewModel(factory = GroupCartViewModelFactory(repository))
    val trackingViewModel: TrackingViewModel = viewModel()
    val scheduledViewModel: ScheduledViewModel = viewModel(factory = ScheduledViewModelFactory(repository))

    val items = listOf(
        Screen.HomeTab,
        Screen.GroupCartTab,
        Screen.TrackingTab,
        Screen.ScheduledTab,
        Screen.ProfileTab
    )

    val navBackStackEntry by dashboardNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (selectedRestaurantForMenu == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    items.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selected = selected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    dashboardNavController.navigate(screen.route) {
                                        popUpTo(Screen.HomeTab.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = FoodiePrimary,
                                selectedTextColor = FoodiePrimary,
                                indicatorColor = FoodiePrimary.copy(alpha = 0.15f),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (selectedRestaurantForMenu != null) {
            RestaurantMenuScreen(
                restaurant = selectedRestaurantForMenu!!,
                repository = repository,
                onBackClick = { selectedRestaurantForMenu = null },
                onOpenGroupCart = {
                    selectedRestaurantForMenu = null
                    dashboardNavController.navigate(Screen.GroupCartTab.route)
                }
            )
        } else {
            NavHost(
                navController = dashboardNavController,
                startDestination = Screen.HomeTab.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.HomeTab.route) {
                    HomeScreen(
                        viewModel = homeViewModel,
                        onRestaurantClick = { restaurant ->
                            selectedRestaurantForMenu = restaurant
                        },
                        onOpenGroupCart = {
                            dashboardNavController.navigate(Screen.GroupCartTab.route)
                        }
                    )
                }

                composable(Screen.GroupCartTab.route) {
                    GroupCartScreen(
                        viewModel = groupCartViewModel,
                        onProceedToCheckout = {
                            dashboardNavController.navigate(Screen.TrackingTab.route)
                        }
                    )
                }

                composable(Screen.TrackingTab.route) {
                    TrackingScreen(
                        viewModel = trackingViewModel,
                        onBackToHome = {
                            dashboardNavController.navigate(Screen.HomeTab.route)
                        }
                    )
                }

                composable(Screen.ScheduledTab.route) {
                    ScheduledScreen(
                        viewModel = scheduledViewModel,
                        onBackToHome = {
                            dashboardNavController.navigate(Screen.HomeTab.route)
                        }
                    )
                }

                composable(Screen.ProfileTab.route) {
                    ProfileScreen(
                        repository = repository,
                        onNavigateToRegistration = onNavigateToRegistration
                    )
                }
            }
        }
    }
}
