package com.homies.men.ui.theme

import androidx.compose.ui.graphics.Color

// Always-pure-white ink for text/icons sitting on colored accents, blue CTAs, or dark photographic overlays
val HomiesOnAccent = Color(0xFFFFFFFF)

// Pearl White Light Mode Palette (warm luminous pearl, intentionally not stark pure white)
val HomiesPearlBg = Color(0xFFF3F1EC)             // Primary Pearl White screen background
val HomiesPearlCard = Color(0xFFFAF8F4)           // Elevated soft pearl card surface
val HomiesPearlSurface = Color(0xFFEAE6DE)        // Subtle input / secondary pearl surface
val HomiesPearlBorder = Color(0xFFDAD5CA)         // Soft warm pearl-slate border
val HomiesPearlInk = Color(0xFF0F2036)            // Deep navy-ink primary text
val HomiesPearlSoftGrey = Color(0xFF52647A)       // Muted slate secondary text
val HomiesPearlHashtagBg = Color(0xFFE3EFFA)      // Soft ice-blue pill background

// Reactive Theme Tokens (automatically switch between Dark Mode and Pearl White Light Mode)
val HomiesPrimary: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF1AA7EC) else Color(0xFF0B88D8)

val HomiesPrimaryDark: Color
    get() = if (HomiesThemeManager.isDarkMode) HomiesThemeManager.darkPalette.hashtagBg else Color(0xFFE3EFFA)

val HomiesPrimaryBorder: Color
    get() = if (HomiesThemeManager.isDarkMode) HomiesThemeManager.darkPalette.border else Color(0xFFBBD3EA)

val HomiesPrimaryAccentText: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF4FC3F7) else Color(0xFF0077C2)

val HomiesBlack: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF000000) else HomiesPearlBg

val HomiesWhite: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFFFFFFFF) else HomiesPearlInk

val HomiesBlackSurface: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF0F0F0F) else HomiesPearlCard

val HomiesBlackInner: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF080808) else HomiesPearlSurface

val HomiesBorderRing: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF181818) else HomiesPearlBorder

val HomiesCardBackground: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF171715) else HomiesPearlCard

val HomiesTagBorder: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF262622) else HomiesPearlBorder

val HomiesTagText: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF58B4E8) else Color(0xFF0E76B8)

val HomiesGray1: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF555555) else Color(0xFF6B7B8E)

val HomiesGray2: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF8A8A8E) else HomiesPearlSoftGrey

val HomiesGray3: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF4A4A4A) else Color(0xFF9AA7B6)

val HomiesGray4: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF2C2C2C) else HomiesPearlBorder

val HomiesSurfaceGray: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF1C1C1E) else HomiesPearlSurface

val HomiesError: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFFFF4D4F) else Color(0xFFD9363E)

val HomiesWarning: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFFFFC107) else Color(0xFFD49400)

val HomiesLogoutBorder: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF4A1D20) else Color(0xFFF0BFC4)

val HomiesLogoutBg: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF2A1415) else Color(0xFFFAE8EA)

// Redesigned Navy / Pearl Design System (Social & Modern Screens)
val HomiesNavyBg: Color
    get() = if (HomiesThemeManager.isDarkMode) HomiesThemeManager.darkPalette.bg else HomiesPearlBg

val HomiesNavyCard: Color
    get() = if (HomiesThemeManager.isDarkMode) HomiesThemeManager.darkPalette.card else HomiesPearlCard

val HomiesElectricBlue: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF079BFA) else Color(0xFF007CE0)

val HomiesCyan: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFF16C9E8) else Color(0xFF0097B8)

val HomiesSoftGrey: Color
    get() = if (HomiesThemeManager.isDarkMode) Color(0xFFAAB7C7) else HomiesPearlSoftGrey

val HomiesNavyBorder: Color
    get() = if (HomiesThemeManager.isDarkMode) HomiesThemeManager.darkPalette.border else HomiesPearlBorder

val HomiesHashtagBg: Color
    get() = if (HomiesThemeManager.isDarkMode) HomiesThemeManager.darkPalette.hashtagBg else HomiesPearlHashtagBg
