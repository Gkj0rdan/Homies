package com.homies.men.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val HomiesDarkColorScheme = darkColorScheme(
    primary = Color(0xFF1AA7EC),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF0D233D),
    onPrimaryContainer = Color(0xFF4FC3F7),
    secondary = Color(0xFF58B4E8),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFF061426),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF0D2035),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1C1C1E),
    onSurfaceVariant = Color(0xFFAAB7C7),
    outline = Color(0xFF203A55),
    error = Color(0xFFFF4D4F),
    onError = Color(0xFFFFFFFF)
)

private val HomiesLightColorScheme = lightColorScheme(
    primary = Color(0xFF0B88D8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = HomiesPearlHashtagBg,
    onPrimaryContainer = Color(0xFF0077C2),
    secondary = Color(0xFF0E76B8),
    onSecondary = Color(0xFFFFFFFF),
    background = HomiesPearlBg,
    onBackground = HomiesPearlInk,
    surface = HomiesPearlCard,
    onSurface = HomiesPearlInk,
    surfaceVariant = HomiesPearlSurface,
    onSurfaceVariant = HomiesPearlSoftGrey,
    outline = HomiesPearlBorder,
    error = Color(0xFFD9363E),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun HomiesTheme(
    darkTheme: Boolean = HomiesThemeManager.isDarkMode,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                val controller = WindowCompat.getInsetsController(it, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) HomiesDarkColorScheme else HomiesLightColorScheme,
        typography = Typography,
        content = content
    )
}
