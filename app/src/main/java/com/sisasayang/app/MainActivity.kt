package com.sisasayang.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sisasayang.app.data.local.AppThemeMode
import com.sisasayang.app.ui.navigation.SisaSayangNavGraph
import com.sisasayang.app.ui.theme.SisaSayangTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val themeRepo = (application as SisaSayangApplication).container.themePreferencesRepository
        setContent {
            val themeMode by themeRepo.themeMode.collectAsState()
            val isDark = when (themeMode) {
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            SisaSayangTheme(darkTheme = isDark) {
                SisaSayangNavGraph()
            }
        }
    }
}