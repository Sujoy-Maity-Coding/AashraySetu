package com.sujoy.aashraysetusuperadmin.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val AppColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = BrandPrimaryContainer,
    onPrimaryContainer = BrandOnPrimaryContainer,
    secondary = BrandPrimary,
    onSecondary = Color.White,
    secondaryContainer = BrandPrimaryContainer,
    onSecondaryContainer = BrandOnPrimaryContainer,
    tertiary = BrandAccent,
    onTertiary = Color.White,
    tertiaryContainer = BrandAccentContainer,
    onTertiaryContainer = Ink,
    background = AppBackground,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = AppSurfaceDim,
    onSurfaceVariant = InkSoft,
    surfaceTint = Color.White,
    outline = Line,
    outlineVariant = LineSoft,
    error = Danger,
    onError = Color.White,
    errorContainer = DangerContainer,
    onErrorContainer = Color(0xFF7F1D1D),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = AppSurfaceDim,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = AppSurfaceHigh
)

private val AppDarkColorScheme = darkColorScheme(
    // Primary stays a strong purple so the hero header and top bars keep white text readable.
    primary = Color(0xFF7C3AED),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A2670),
    onPrimaryContainer = BrandPrimaryContainer,
    secondary = Color(0xFF7C3AED),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3A2670),
    onSecondaryContainer = BrandPrimaryContainer,
    tertiary = Color(0xFFF472B6),
    onTertiary = Color(0xFF3B0A24),
    tertiaryContainer = Color(0xFF5A1238),
    onTertiaryContainer = BrandAccentContainer,
    background = Color(0xFF13101E),
    onBackground = Color(0xFFEDE9F8),
    surface = Color(0xFF1D1930),
    onSurface = Color(0xFFEDE9F8),
    surfaceVariant = Color(0xFF282340),
    onSurfaceVariant = Color(0xFFB8B0D0),
    surfaceTint = Color(0xFF1D1930),
    outline = Color(0xFF4A4468),
    outlineVariant = Color(0xFF332E4D),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5F1A1A),
    onErrorContainer = Color(0xFFFEE2E2),
    surfaceContainerLowest = Color(0xFF100D1A),
    surfaceContainerLow = Color(0xFF1D1930),
    surfaceContainer = Color(0xFF282340),
    surfaceContainerHigh = Color(0xFF1D1930),
    surfaceContainerHighest = Color(0xFF332E4D)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SuperAdminAashraySetuTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)

            // Every screen starts with the purple header, so the clock and battery
            // (status bar icons) must always be LIGHT, in light and dark mode.
            controller.isAppearanceLightStatusBars = false

            // Bottom of the screen follows the theme:
            // dark icons on the light background, light icons on the dark background.
            controller.isAppearanceLightNavigationBars = !darkTheme

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) AppDarkColorScheme else AppColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}