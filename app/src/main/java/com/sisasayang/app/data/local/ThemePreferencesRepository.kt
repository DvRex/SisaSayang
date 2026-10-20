package com.sisasayang.app.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Supported application theme modes.
 */
enum class AppThemeMode(val displayName: String, val description: String) {
    SYSTEM(
        displayName = "Ikuti Sistem",
        description = "Menyesuaikan otomatis dengan setelan tema perangkat"
    ),
    LIGHT(
        displayName = "Mode Terang",
        description = "Warna hangat & cerah khas jurnal SisaSayang"
    ),
    DARK(
        displayName = "Mode Gelap",
        description = "Kontras nyaman untuk penggunaan minim cahaya"
    )
}

/**
 * Local persistent repository for application theme preference.
 * Backed by SharedPreferences with reactive StateFlow updates.
 */
class ThemePreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(loadStoredThemeMode())
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private fun loadStoredThemeMode(): AppThemeMode {
        val storedName = prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.name)
        return try {
            AppThemeMode.valueOf(storedName ?: AppThemeMode.SYSTEM.name)
        } catch (_: IllegalArgumentException) {
            AppThemeMode.SYSTEM
        }
    }

    /**
     * Persist theme preference and immediately emit to active observers.
     */
    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    companion object {
        private const val PREFS_NAME = "sisasayang_theme_preferences"
        private const val KEY_THEME_MODE = "key_app_theme_mode"
    }
}
