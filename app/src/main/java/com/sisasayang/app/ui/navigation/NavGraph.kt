package com.sisasayang.app.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.graphicsLayer
import com.sisasayang.app.ui.animation.MotionTokens
import com.sisasayang.app.ui.splash.SplashScreen
import com.sisasayang.app.ui.AppViewModelProvider
import com.sisasayang.app.ui.history.HistoryScreen
import com.sisasayang.app.ui.home.HomeScreen
import com.sisasayang.app.ui.inventory.AddEditFoodScreen
import com.sisasayang.app.ui.inventory.AddEditFoodViewModel
import com.sisasayang.app.ui.inventory.FoodDetailScreen
import com.sisasayang.app.ui.inventory.FoodDetailViewModel
import com.sisasayang.app.ui.inventory.InventoryScreen
import com.sisasayang.app.ui.inventory.InventoryViewModel
import com.sisasayang.app.ui.rescuemeal.RescueMealScreen
import com.sisasayang.app.ui.rescuemeal.RescueMealViewModel

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(Screen.Home.route, "Beranda", Icons.Default.Home)
    object Inventory : BottomNavItem(Screen.Inventory.route, "Inventaris", Icons.Default.Inventory2)
    object RescueMeal : BottomNavItem(Screen.RescueMeal.route, "Rescue Meal", Icons.Default.Restaurant)
    object History : BottomNavItem(Screen.History.route, "Riwayat", Icons.Default.History)
}

@Composable
fun SisaSayangNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Inventory,
        BottomNavItem.RescueMeal,
        BottomNavItem.History
    )

    val isBottomBarVisible = bottomNavItems.any { it.route == currentRoute }

    // Shared InventoryViewModel so Home, Inventory, and RescueMeal screens share state
    val inventoryViewModel: InventoryViewModel = viewModel(factory = AppViewModelProvider.Factory)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (isBottomBarVisible) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.border(
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    )
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.12f else 1.0f,
                            animationSpec = MotionTokens.tactileSpring(dampingRatio = 0.8f, stiffness = 500f),
                            label = "navIconScale"
                        )
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Box(modifier = Modifier.graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }) {
                                    Icon(item.icon, contentDescription = item.title)
                                }
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = MotionTokens.mediumTween()) },
            exitTransition = { fadeOut(animationSpec = MotionTokens.fastTween()) },
            popEnterTransition = { fadeIn(animationSpec = MotionTokens.mediumTween()) },
            popExitTransition = { fadeOut(animationSpec = MotionTokens.fastTween()) }
        ) {
            // 0. Splash Screen
            composable(Screen.Splash.route) {
                SplashScreen(
                    onSplashComplete = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // 1. Home Screen
            composable(Screen.Home.route) {
                val uiState by inventoryViewModel.uiState.collectAsState()
                val homeUiState = uiState.copy(foodList = uiState.allFoods)
                HomeScreen(
                    uiState = homeUiState,
                    onNavigateToInventory = {
                        navController.navigate(Screen.Inventory.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddFoodClick = {
                        navController.navigate(Screen.AddFood.route)
                    },
                    onFoodClick = { foodId ->
                        navController.navigate(Screen.FoodDetail.createRoute(foodId))
                    }
                )
            }

            // 2. Inventory Screen
            composable(Screen.Inventory.route) {
                val uiState by inventoryViewModel.uiState.collectAsState()
                val selectedLocation by inventoryViewModel.selectedLocation.collectAsState()
                InventoryScreen(
                    uiState = uiState,
                    selectedLocation = selectedLocation,
                    onLocationSelected = { inventoryViewModel.selectLocation(it) },
                    onFilterSelected = { loc, custom -> inventoryViewModel.selectFilter(loc, custom) },
                    onSearchQueryChange = { inventoryViewModel.setSearchQuery(it) },
                    onClearSearch = { inventoryViewModel.clearSearchQuery() },
                    onCategorySelected = { inventoryViewModel.selectCategory(it) },
                    onStatusSelected = { inventoryViewModel.selectStatus(it) },
                    onSortSelected = { inventoryViewModel.selectSort(it) },
                    onResetFilters = { inventoryViewModel.resetFilters() },
                    onAddFoodClick = {
                        navController.navigate(Screen.AddFood.route)
                    },
                    onFoodClick = { foodId ->
                        navController.navigate(Screen.FoodDetail.createRoute(foodId))
                    }
                )
            }

            // 3. Add Food Screen
            composable(Screen.AddFood.route) {
                val addEditViewModel: AddEditFoodViewModel = viewModel(factory = AppViewModelProvider.Factory)
                AddEditFoodScreen(
                    foodId = 0L,
                    viewModel = addEditViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // 4. Edit Food Screen
            composable(
                route = Screen.EditFood.route,
                arguments = listOf(
                    navArgument("foodId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val foodId = backStackEntry.arguments?.getLong("foodId") ?: 0L
                val addEditViewModel: AddEditFoodViewModel = viewModel(factory = AppViewModelProvider.Factory)
                AddEditFoodScreen(
                    foodId = foodId,
                    viewModel = addEditViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // 5. Food Detail Screen
            composable(
                route = Screen.FoodDetail.route,
                arguments = listOf(
                    navArgument("foodId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val foodId = backStackEntry.arguments?.getLong("foodId") ?: 0L
                val detailViewModel: FoodDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
                FoodDetailScreen(
                    foodId = foodId,
                    viewModel = detailViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditClick = { id ->
                        navController.navigate(Screen.EditFood.createRoute(id))
                    }
                )
            }

            // 6. Rescue Meal Screen
            composable(Screen.RescueMeal.route) {
                val inventoryUiState by inventoryViewModel.uiState.collectAsState()
                val rescueViewModel: RescueMealViewModel = viewModel(factory = AppViewModelProvider.Factory)
                RescueMealScreen(
                    foodList = inventoryUiState.allFoods,
                    onAddFoodClick = {
                        navController.navigate(Screen.AddFood.route)
                    },
                    onFoodClick = { foodId ->
                        navController.navigate(Screen.FoodDetail.createRoute(foodId))
                    },
                    onNavigateToHistory = {
                        navController.navigate(Screen.History.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    viewModel = rescueViewModel
                )
            }

            // 7. History Screen
            composable(Screen.History.route) {
                val historyViewModel: com.sisasayang.app.ui.history.HistoryViewModel =
                    viewModel(factory = AppViewModelProvider.Factory)
                HistoryScreen(
                    viewModel = historyViewModel,
                    onNavigateToInventory = {
                        navController.navigate(Screen.Inventory.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}
