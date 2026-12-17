package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val JoghdLightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = Mint,
    onPrimaryContainer = ForestGreen,
    secondary = ForestGreen,
    onSecondary = Color.White,
    secondaryContainer = MintSoft,
    onSecondaryContainer = ForestGreenDark,
    tertiary = Gold,
    onTertiary = ForestGreenDark,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = ForestGreenDark,
    background = Cream,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = CreamWarm,
    onSurfaceVariant = TextSecondary,
    outline = BorderSoft,
    outlineVariant = Mint,
    error = HeartCoral,
    onError = Color.White,
    errorContainer = HeartCoralSoft,
    onErrorContainer = HeartCoral
)

private val JoghdDarkColorScheme = darkColorScheme(
    primary = PrimaryGreen,
    onPrimary = ForestGreenDark,
    primaryContainer = ForestGreen,
    onPrimaryContainer = Mint,
    secondary = Mint,
    onSecondary = ForestGreenDark,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = Mint,
    tertiary = Gold,
    onTertiary = ForestGreenDark,
    tertiaryContainer = Color(0xFF423310),
    onTertiaryContainer = Gold,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = ForestGreen,
    error = HeartCoral,
    onError = Color.White,
    errorContainer = Color(0xFF4B1E1E),
    onErrorContainer = Color(0xFFFFB4AB)
)

@Composable
fun JoghdTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    layoutDirection: LayoutDirection = LayoutDirection.Rtl,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) JoghdDarkColorScheme else JoghdLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JoghdTypography,
            shapes = JoghdShapes,
            content = content
        )
    }
}
