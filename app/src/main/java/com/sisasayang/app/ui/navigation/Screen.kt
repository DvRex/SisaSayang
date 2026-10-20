package com.sisasayang.app.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Inventory : Screen("inventory")
    object RescueMeal : Screen("rescue_meal")
    object History : Screen("history")
    object AddFood : Screen("food/add")
    object EditFood : Screen("food/{foodId}/edit") {
        fun createRoute(foodId: Long): String = "food/$foodId/edit"
    }
    object FoodDetail : Screen("food/{foodId}") {
        fun createRoute(foodId: Long): String = "food/$foodId"
    }
}
