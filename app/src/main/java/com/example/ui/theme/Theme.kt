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

private val KrishiLightColorScheme = lightColorScheme(
    primary = PaddyGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = MintSurfaceContainer,
    onPrimaryContainer = PaddyGreenPrimary,
    secondary = HarvestGold,
    onSecondary = Color.White,
    secondaryContainer = HarvestGoldContainer,
    onSecondaryContainer = Color(0xFF5D3400),
    tertiary = SkyBlueAccent,
    onTertiary = Color.White,
    tertiaryContainer = SkyBlueContainer,
    onTertiaryContainer = Color(0xFF00344F),
    background = SoftFieldWhite,
    onBackground = Color(0xFF142016),
    surface = Color.White,
    onSurface = Color(0xFF142016),
    surfaceVariant = Color(0xFFEAF2EB),
    onSurfaceVariant = Color(0xFF425445),
    outline = Color(0xFFC4D6C6),
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertRed
)

private val KrishiDarkColorScheme = darkColorScheme(
    primary = DarkMintPrimary,
    onPrimary = Color(0xFF052909),
    primaryContainer = DarkMintContainer,
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFFFFB74D),
    onSecondary = Color(0xFF3E2200),
    secondaryContainer = Color(0xFF573300),
    onSecondaryContainer = Color(0xFFFFE0B2),
    tertiary = Color(0xFF81D4FA),
    onTertiary = Color(0xFF00344F),
    tertiaryContainer = Color(0xFF004C70),
    onTertiaryContainer = Color(0xFFE1F5FE),
    background = DarkForestBg,
    onBackground = Color(0xFFE5F0E6),
    surface = DarkForestSurface,
    onSurface = Color(0xFFE5F0E6),
    surfaceVariant = DarkForestCard,
    onSurfaceVariant = Color(0xFFB5C9B7),
    outline = Color(0xFF384D3B),
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF4A0A0A),
    errorContainer = Color(0xFF691515),
    onErrorContainer = Color(0xFFFFCDD2)
)

val KrishiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KrishiBondhuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> KrishiDarkColorScheme
        else -> KrishiLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KrishiShapes,
        content = content
    )
}
