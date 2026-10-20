package com.sisasayang.app.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisasayang.app.data.local.AppThemeMode
import com.sisasayang.app.data.local.ThemePreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel managing application theme mode selection and observation.
 */
class ThemeViewModel(
    private val themePreferencesRepository: ThemePreferencesRepository
) : ViewModel() {

    val themeMode: StateFlow<AppThemeMode> = themePreferencesRepository.themeMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = themePreferencesRepository.themeMode.value
        )

    fun setThemeMode(mode: AppThemeMode) {
        themePreferencesRepository.setThemeMode(mode)
    }
}
