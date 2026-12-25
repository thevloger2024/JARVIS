package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class GlassTokens(
    val cardFill: Color,
    val cardFillElevated: Color,
    val cardBorder: Color,
    val navBarFill: Color,
    val ambientWashTop: Color,
    val ambientWashBottom: Color,
    val statusReady: Color,
    val statusReadyBg: Color,
    val statusPlanned: Color,
    val statusPlannedBg: Color,
    val statusBlocked: Color,
    val statusBlockedBg: Color,
    val statusInfo: Color,
    val statusInfoBg: Color,
    val isDark: Boolean
)

val LightGlassTokens = GlassTokens(
    cardFill = Color(0xCCFFFFFF),
    cardFillElevated = Color(0xE8FFFFFF),
    cardBorder = Color(0xFFDAE2EC),
    navBarFill = Color(0xEBF6F8FB),
    ambientWashTop = Color(0xFFE1EAF4),
    ambientWashBottom = Color(0xFFEAF1F0),
    statusReady = StatusReadyLight,
    statusReadyBg = StatusReadyBgLight,
    statusPlanned = StatusPlannedLight,
    statusPlannedBg = StatusPlannedBgLight,
    statusBlocked = StatusBlockedLight,
    statusBlockedBg = StatusBlockedBgLight,
    statusInfo = StatusInfoLight,
    statusInfoBg = StatusInfoBgLight,
    isDark = false
)

val DarkGlassTokens = GlassTokens(
    cardFill = Color(0xCC172029),
    cardFillElevated = Color(0xE01D2834),
    cardBorder = Color(0xFF2C3947),
    navBarFill = Color(0xEB131A22),
    ambientWashTop = Color(0xFF172636),
    ambientWashBottom = Color(0xFF132221),
    statusReady = StatusReadyDark,
    statusReadyBg = StatusReadyBgDark,
    statusPlanned = StatusPlannedDark,
    statusPlannedBg = StatusPlannedBgDark,
    statusBlocked = StatusBlockedDark,
    statusBlockedBg = StatusBlockedBgDark,
    statusInfo = StatusInfoDark,
    statusInfoBg = StatusInfoBgDark,
    isDark = true
)

val LocalGlassTokens = staticCompositionLocalOf { LightGlassTokens }

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

@Composable
fun JarvisTheme(
    themeMode: String = "SYSTEM",
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val glassTokens = if (useDark) DarkGlassTokens else LightGlassTokens

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDark
            insetsController.isAppearanceLightNavigationBars = !useDark
        }
    }

    CompositionLocalProvider(LocalGlassTokens provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JarvisTypography,
            shapes = JarvisShapes,
            content = content
        )
    }
}
