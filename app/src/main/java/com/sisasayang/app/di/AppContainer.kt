package com.sisasayang.app.di

import android.content.Context
import com.sisasayang.app.data.local.AppDatabase
import com.sisasayang.app.data.repository.FoodRepositoryImpl
import com.sisasayang.app.domain.repository.FoodRepository

interface AppContainer {
    val foodRepository: FoodRepository
    val themePreferencesRepository: com.sisasayang.app.data.local.ThemePreferencesRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    override val foodRepository: FoodRepository by lazy {
        FoodRepositoryImpl(
            foodDao = database.foodDao(),
            customStorageLocationDao = database.customStorageLocationDao(),
            foodActionDao = database.foodActionDao(),
            database = database
        )
    }

    override val themePreferencesRepository: com.sisasayang.app.data.local.ThemePreferencesRepository by lazy {
        com.sisasayang.app.data.local.ThemePreferencesRepository(context)
    }
}
