package com.homies.men.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

enum class DarkThemePalette(
    val key: String,
    val label: String,
    val bg: Color,
    val card: Color,
    val surface: Color,
    val border: Color,
    val hashtagBg: Color,
    val bottomNav: Color,
    val bottomNavBorder: Color
) {
    OBSIDIAN_BLUE(
        key = "obsidian_blue",
        label = "Obsidian",
        bg = Color(0xFF02060E),
        card = Color(0xFF08111F),
        surface = Color(0xFF0C182B),
        border = Color(0xFF172840),
        hashtagBg = Color(0xFF0B1C33),
        bottomNav = Color(0xFF040A14),
        bottomNavBorder = Color(0xFF13243B)
    ),
    DEEP_MIDNIGHT(
        key = "deep_midnight",
        label = "Deep Blue",
        bg = Color(0xFF040D1C),
        card = Color(0xFF0A182E),
        surface = Color(0xFF0F213D),
        border = Color(0xFF1B3354),
        hashtagBg = Color(0xFF0E2340),
        bottomNav = Color(0xFF061124),
        bottomNavBorder = Color(0xFF172B47)
    ),
    CLASSIC_NAVY(
        key = "classic_navy",
        label = "Classic",
        bg = Color(0xFF061426),
        card = Color(0xFF0D2035),
        surface = Color(0xFF1C1C1E),
        border = Color(0xFF203A55),
        hashtagBg = Color(0xFF102A45),
        bottomNav = Color(0xFF0A1426),
        bottomNavBorder = Color(0xFF1A2E4C)
    );

    companion object {
        fun fromKey(key: String?): DarkThemePalette =
            entries.firstOrNull { it.key == key } ?: OBSIDIAN_BLUE
    }
}

/**
 * Reactive app-wide theme manager for Homies (Dark Mode by default, Pearl White Light Mode,
 * plus selectable Dark Theme Shade presets inside Account & Settings).
 */
object HomiesThemeManager {
    private const val PREFS_NAME = "homies_theme_prefs"
    private const val KEY_IS_DARK_MODE = "is_dark_mode"
    private const val KEY_DARK_PALETTE = "dark_palette"

    var isDarkMode by mutableStateOf(true)
        private set

    var darkPalette by mutableStateOf(DarkThemePalette.OBSIDIAN_BLUE)
        private set

    fun init(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        isDarkMode = prefs.getBoolean(KEY_IS_DARK_MODE, true)
        darkPalette = DarkThemePalette.fromKey(prefs.getString(KEY_DARK_PALETTE, DarkThemePalette.OBSIDIAN_BLUE.key))
    }

    fun setDarkMode(context: Context, dark: Boolean) {
        isDarkMode = dark
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_DARK_MODE, dark)
            .apply()
    }

    fun setDarkPalette(context: Context, palette: DarkThemePalette) {
        darkPalette = palette
        isDarkMode = true
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DARK_PALETTE, palette.key)
            .putBoolean(KEY_IS_DARK_MODE, true)
            .apply()
    }

    fun toggle(context: Context) {
        setDarkMode(context, !isDarkMode)
    }
}
