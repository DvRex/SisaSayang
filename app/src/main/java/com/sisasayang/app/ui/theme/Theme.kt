package com.sisasayang.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = FreshGreen,
    onPrimary = Color.White,
    primaryContainer = FreshGreenContainer,
    onPrimaryContainer = OnFreshGreenContainer,

    secondary = ButterYellow,
    onSecondary = DeepOlive,
    secondaryContainer = ButterYellowContainer,
    onSecondaryContainer = OnButterYellowContainer,

    tertiary = TomatoCoral,
    onTertiary = Color.White,
    tertiaryContainer = TomatoCoralContainer,
    onTertiaryContainer = OnTomatoCoralContainer,

    background = WarmCream,
    onBackground = DeepOlive,

    surface = WarmCreamSurface,
    onSurface = DeepOlive,
    surfaceVariant = WarmCreamContainer,
    onSurfaceVariant = DeepOliveMuted,

    outline = DeepOliveOutline,
    outlineVariant = DeepOliveSubtle,

    error = TomatoCoralDark,
    onError = Color.White,
    errorContainer = TomatoCoralContainer,
    onErrorContainer = OnTomatoCoralContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = FreshGreenLight,
    onPrimary = DeepOlive,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = FreshGreenContainer,

    secondary = ButterYellow,
    onSecondary = DeepOlive,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = ButterYellowContainer,

    tertiary = TomatoCoral,
    onTertiary = Color.White,
    tertiaryContainer = DarkSurfaceVariant,
    onTertiaryContainer = TomatoCoralContainer,

    background = DarkBackground,
    onBackground = DarkOnSurface,

    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,

    outline = DeepOliveMuted,
    outlineVariant = DeepOliveSubtle,

    error = TomatoCoral,
    onError = Color.White,
    errorContainer = DarkSurfaceVariant,
    onErrorContainer = TomatoCoralContainer
)

@Composable
fun SisaSayangTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Fixed to false by default to ensure SisaSayang brand identity is preserved
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}