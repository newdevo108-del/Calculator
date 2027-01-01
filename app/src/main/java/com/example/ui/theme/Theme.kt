package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = AmberCore,
    onPrimary = Color(0xFF0A0A0A),
    primaryContainer = AmberSoftDark,
    onPrimaryContainer = AmberBright,
    secondary = DarkKeyUtility,
    onSecondary = DarkTextPrimary,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkKeyBorder,
    error = DarkError,
    onError = Color(0xFF1A0608),
)

private val LightColorScheme = lightColorScheme(
    primary = AmberLightMode,
    onPrimary = Color.White,
    primaryContainer = AmberSoftLight,
    onPrimaryContainer = AmberLightMode,
    secondary = LightKeyUtility,
    onSecondary = LightTextPrimary,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = LightTextSecondary,
    outline = LightKeyBorder,
    error = LightError,
    onError = Color.White,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

val LocalCalcKeyPalette = staticCompositionLocalOf { DarkKeyPalette }

object CalcTheme {
    val keys: CalcKeyPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalCalcKeyPalette.current
}

@Composable
fun CalcFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val keyPalette = if (darkTheme) DarkKeyPalette else LightKeyPalette

    CompositionLocalProvider(LocalCalcKeyPalette provides keyPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
