package com.vibecode.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * VibeCode dark color scheme — VS Code Dark inspired.
 */
private val DarkColorScheme = darkColorScheme(
    primary = VSDarkColors.Primary,
    onPrimary = Color.White,
    primaryContainer = VSDarkColors.PrimaryVariant,
    onPrimaryContainer = Color.White,
    secondary = VSDarkColors.Secondary,
    onSecondary = VSDarkColors.TextPrimary,
    secondaryContainer = VSDarkColors.SurfaceVariant,
    onSecondaryContainer = VSDarkColors.TextPrimary,
    tertiary = VSDarkColors.Accent,
    onTertiary = Color.White,
    background = VSDarkColors.Background,
    onBackground = VSDarkColors.TextPrimary,
    surface = VSDarkColors.Surface,
    onSurface = VSDarkColors.TextPrimary,
    surfaceVariant = VSDarkColors.SurfaceVariant,
    onSurfaceVariant = VSDarkColors.TextSecondary,
    error = VSDarkColors.Error,
    onError = Color.White,
    outline = VSDarkColors.Border,
    outlineVariant = VSDarkColors.Divider,
    inverseSurface = VSLightColors.Surface,
    inverseOnSurface = VSLightColors.TextPrimary,
    inversePrimary = VSLightColors.Primary,
    surfaceTint = VSDarkColors.Primary
)

/**
 * VibeCode light color scheme — VS Code Light inspired.
 */
private val LightColorScheme = lightColorScheme(
    primary = VSLightColors.Primary,
    onPrimary = Color.White,
    primaryContainer = VSLightColors.PrimaryVariant,
    onPrimaryContainer = Color.White,
    secondary = VSLightColors.Secondary,
    onSecondary = VSLightColors.TextPrimary,
    secondaryContainer = VSLightColors.SurfaceVariant,
    onSecondaryContainer = VSLightColors.TextPrimary,
    tertiary = VSLightColors.Accent,
    onTertiary = Color.White,
    background = VSLightColors.Background,
    onBackground = VSLightColors.TextPrimary,
    surface = VSLightColors.Surface,
    onSurface = VSLightColors.TextPrimary,
    surfaceVariant = VSLightColors.SurfaceVariant,
    onSurfaceVariant = VSLightColors.TextSecondary,
    error = VSLightColors.Error,
    onError = Color.White,
    outline = VSLightColors.Border,
    outlineVariant = VSLightColors.Divider,
    inverseSurface = VSDarkColors.Surface,
    inverseOnSurface = VSDarkColors.TextPrimary,
    inversePrimary = VSDarkColors.Primary,
    surfaceTint = VSLightColors.Primary
)

/**
 * VibeCode theme composable.
 * Supports dark, light, and system-default theme modes.
 *
 * @param themeMode "dark", "light", or "system"
 * @param content Composable content
 */
@Composable
fun VibeCodeTheme(
    themeMode: String = "dark",
    content: @Composable () -> Unit
) {
    val isDarkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDarkTheme) DarkColorScheme else LightColorScheme

    // Set system bar colors to match theme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Use editor background color for status bar
            window.statusBarColor = if (isDarkTheme) {
                VSDarkColors.EditorBackground.toArgb()
            } else {
                VSLightColors.EditorBackground.toArgb()
            }
            // Navigation bar matches panel background
            window.navigationBarColor = if (isDarkTheme) {
                VSDarkColors.StatusBarBackground.toArgb()
            } else {
                VSLightColors.StatusBarBackground.toArgb()
            }

            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDarkTheme
            insetsController.isAppearanceLightNavigationBars = !isDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VibeCodeTypography,
        content = content
    )
}
