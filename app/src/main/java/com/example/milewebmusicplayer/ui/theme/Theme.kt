package com.example.milewebmusicplayer.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = VibrantPurple,
    onPrimary = TextPrimary,
    primaryContainer = DeepPurple,
    onPrimaryContainer = TextPrimary,
    
    secondary = ElectricBlue,
    onSecondary = TextPrimary,
    secondaryContainer = CyanAccent,
    onSecondaryContainer = TextPrimary,
    
    tertiary = PinkAccent,
    onTertiary = TextPrimary,
    tertiaryContainer = TealAccent,
    onTertiaryContainer = TextPrimary,
    
    background = DarkBackground,
    onBackground = TextPrimary,
    
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary,
    
    error = PinkAccent,
    onError = TextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = VibrantPurple,
    onPrimary = TextPrimary,
    primaryContainer = DeepPurple.copy(alpha = 0.2f),
    onPrimaryContainer = DeepPurple,
    
    secondary = ElectricBlue,
    onSecondary = TextPrimary,
    secondaryContainer = CyanAccent.copy(alpha = 0.2f),
    onSecondaryContainer = ElectricBlue,
    
    tertiary = PinkAccent,
    onTertiary = TextPrimary,
    tertiaryContainer = TealAccent.copy(alpha = 0.2f),
    onTertiaryContainer = PinkAccent,
    
    background = LightBackground,
    onBackground = DarkBackground,
    
    surface = LightSurface,
    onSurface = DarkBackground,
    surfaceVariant = LightCard,
    onSurfaceVariant = TextTertiary,
    
    error = PinkAccent,
    onError = TextPrimary
)

@Composable
fun MileWebMusicPlayerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
