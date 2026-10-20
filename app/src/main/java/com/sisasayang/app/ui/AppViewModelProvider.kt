package com.sisasayang.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sisasayang.app.SisaSayangApplication
import com.sisasayang.app.ui.history.HistoryViewModel
import com.sisasayang.app.ui.inventory.AddEditFoodViewModel
import com.sisasayang.app.ui.inventory.FoodDetailViewModel
import com.sisasayang.app.ui.inventory.InventoryViewModel
import com.sisasayang.app.ui.rescuemeal.RescueMealViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            InventoryViewModel(
                foodRepository = sisaSayangApplication().container.foodRepository
            )
        }
        initializer {
            AddEditFoodViewModel(
                foodRepository = sisaSayangApplication().container.foodRepository
            )
        }
        initializer {
            FoodDetailViewModel(
                foodRepository = sisaSayangApplication().container.foodRepository
            )
        }
        initializer {
            HistoryViewModel(
                foodRepository = sisaSayangApplication().container.foodRepository
            )
        }
        initializer {
            RescueMealViewModel(
                foodRepository = sisaSayangApplication().container.foodRepository
            )
        }
        initializer {
            com.sisasayang.app.ui.theme.ThemeViewModel(
                themePreferencesRepository = sisaSayangApplication().container.themePreferencesRepository
            )
        }
    }
}

fun CreationExtras.sisaSayangApplication(): SisaSayangApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SisaSayangApplication)
