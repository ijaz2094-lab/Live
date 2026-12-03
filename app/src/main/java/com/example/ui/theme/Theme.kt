package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LiveStarDarkColorScheme = darkColorScheme(
    primary = CoralPulse,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4E1027),
    onPrimaryContainer = Color(0xFFFFD9E1),
    secondary = ElectricViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF331B66),
    onSecondaryContainer = Color(0xFFE9DDFF),
    tertiary = StarGold,
    onTertiary = Color(0xFF281900),
    tertiaryContainer = Color(0xFF473100),
    onTertiaryContainer = StarGoldSoft,
    background = ObsidianBg,
    onBackground = DarkTextPrimary,
    surface = VelvetSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = VelvetCard,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerHigh = VelvetElevated,
    outline = DarkOutline,
    error = Color(0xFFFF5A79),
    onError = Color.White
)

private val LiveStarLightColorScheme = lightColorScheme(
    primary = CoralPulse,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE2E8),
    onPrimaryContainer = Color(0xFF5D0019),
    secondary = ElectricViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE7FF),
    onSecondaryContainer = Color(0xFF2C0E66),
    tertiary = Color(0xFFD98200),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0C7),
    onTertiaryContainer = Color(0xFF472900),
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerHigh = LightElevated,
    outline = LightOutline,
    error = Color(0xFFD32F4F),
    onError = Color.White
)

val LiveStarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LiveStarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> LiveStarDarkColorScheme
        else -> LiveStarLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LiveStarShapes,
        content = content
    )
}
