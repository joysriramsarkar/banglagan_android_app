package com.example.banglagan.ui.theme

import android.app.Activity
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
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/**
 * Web-mirrored shapes: the web app uses rounded-xl / rounded-2xl / rounded-3xl
 * cards and pills, so every Material component inherits generous corners.
 */
val BanglaGanShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = TealOnPrimary,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = TealOnPrimaryContainer,
    secondary = BeigeCard,
    onSecondary = BeigeOnSecondary,
    secondaryContainer = BeigeCard,
    onSecondaryContainer = BeigeOnCard,
    tertiary = GoldenAccent,
    onTertiary = GoldenOnAccent,
    tertiaryContainer = GoldenContainer,
    onTertiaryContainer = GoldenOnContainer,
    background = Color.White,
    onBackground = InkText,
    surface = Color.White,
    onSurface = InkText,
    surfaceVariant = BeigeMuted,
    onSurfaceVariant = MutedText,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBFAF2),
    surfaceContainer = BeigeMuted,
    surfaceContainerHigh = Color(0xFFF1F0DC),
    surfaceContainerHighest = Color(0xFFEDEBD6),
    outline = Color(0xFFCFC9A3),
    outlineVariant = BeigeBorder.copy(alpha = 0.9f),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    scrim = Color.Black
)

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealOnPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = TealOnContainerDark,
    secondary = BeigeSecondaryDark,
    onSecondary = InkTextDark,
    secondaryContainer = Color(0xFF1C1C14),
    onSecondaryContainer = BeigeCard,
    tertiary = GoldenAccentDark,
    onTertiary = GoldenOnAccent,
    tertiaryContainer = GoldenContainerDark,
    onTertiaryContainer = GoldenOnContainerDark,
    background = Color(0xFF0A0A0A),
    onBackground = InkTextDark,
    surface = Color(0xFF0A0A0A),
    onSurface = InkTextDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = MutedTextDark,
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = Color(0xFF111111),
    surfaceContainer = CardDark,
    surfaceContainerHigh = Color(0xFF1E1E1E),
    surfaceContainerHighest = SurfaceVariantDark,
    outline = Color(0xFF3A3A3A),
    outlineVariant = Color(0xFF262626),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA),
    scrim = Color.Black
)

@Composable
fun BanglaGanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Brand identity (teal/beige/gold) must stay stable — opt-in to wallpaper
    // dynamic colour only if explicitly requested.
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

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Web header sits on the (white) background, not on primary.
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BanglaGanShapes,
        content = content
    )
}
