package com.homies.men.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val HomiesDarkColorScheme = darkColorScheme(
    primary = HomiesPrimary,
    onPrimary = HomiesWhite,
    primaryContainer = HomiesPrimaryDark,
    onPrimaryContainer = HomiesPrimaryAccentText,
    secondary = HomiesTagText,
    onSecondary = HomiesWhite,
    background = HomiesBlack,
    onBackground = HomiesWhite,
    surface = HomiesBlackSurface,
    onSurface = HomiesWhite,
    surfaceVariant = HomiesSurfaceGray,
    onSurfaceVariant = HomiesGray2,
    outline = HomiesGray4,
    error = HomiesError,
    onError = HomiesWhite
)

@Composable
fun HomiesTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(it, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = HomiesDarkColorScheme,
        typography = Typography,
        content = content
    )
}
