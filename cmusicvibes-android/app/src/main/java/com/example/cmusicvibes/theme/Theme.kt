package com.example.cmusicvibes.theme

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

private val DefaultThemeColor = Color(0xFFED5564)

private val DarkColorScheme = darkColorScheme(
    primary = DefaultThemeColor,
    secondary = Color(0xFFE57373),
    tertiary = Color(0xFFFF8A80)
)

private val LightColorScheme = lightColorScheme(
    primary = DefaultThemeColor,
    secondary = Color(0xFFD32F2F),
    tertiary = Color(0xFFC62828)
)

@Composable
fun CMusicVibesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val finalColorScheme = if (darkTheme && pureBlack) {
        colorScheme.copy(surface = Color.Black, background = Color.Black)
    } else {
        colorScheme
    }

    MaterialTheme(
        colorScheme = finalColorScheme,
        typography = Typography,
        content = content
    )
}
