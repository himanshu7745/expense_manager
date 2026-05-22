package com.expenssmanager.ui.theme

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
    primary = LedgerMint,
    onPrimary = LedgerInk,
    primaryContainer = LedgerGreenDark,
    onPrimaryContainer = Color.White,
    secondary = LedgerGold,
    onSecondary = LedgerInk,
    tertiary = LedgerCoral,
    background = Color(0xFF071B1B),
    onBackground = Color(0xFFEAF3EF),
    surface = LedgerSurfaceDark,
    onSurface = Color(0xFFEAF3EF),
    surfaceVariant = Color(0xFF244545),
    onSurfaceVariant = Color(0xFFC6D5D0),
    error = Color(0xFFFFB4AB)
)

private val LightColorScheme = lightColorScheme(
    primary = LedgerGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F2EC),
    onPrimaryContainer = LedgerGreenDark,
    secondary = LedgerGold,
    onSecondary = LedgerInk,
    secondaryContainer = Color(0xFFFFE5B5),
    onSecondaryContainer = LedgerInk,
    tertiary = LedgerCoral,
    onTertiary = Color.White,
    background = LedgerPaper,
    onBackground = LedgerInk,
    surface = LedgerSurface,
    onSurface = LedgerInk,
    surfaceVariant = Color(0xFFEDE6D6),
    onSurfaceVariant = Color(0xFF5C675F),
    error = Color(0xFFBA1A1A)
)

@Composable
fun ExpenssManagerTheme(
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
