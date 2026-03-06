package com.example.common.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PokeRedLight,
    onPrimary = PokeRedDark,
    primaryContainer = PokeRed,
    onPrimaryContainer = Color.White,

    secondary = PokeBlueLight,
    onSecondary = PokeBlue,

    tertiary = PokeYellow,
    onTertiary = Color.Black,

    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = Color(0xFF2D2D2D)
)

private val LightColorScheme = lightColorScheme(
    primary = PokeRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD4),
    onPrimaryContainer = PokeRedDark,

    secondary = PokeBlue,
    onSecondary = Color.White,

    tertiary = PokeYellowDark,
    onTertiary = Color.White,

    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = Color(0xFFE7E0EC)
)

@Composable
fun PokeAppsTheme(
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