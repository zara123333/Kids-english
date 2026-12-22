package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = Color.White,
    primaryContainer = SkyBlueSoft,
    onPrimaryContainer = SkyBlueDeep,
    secondary = CoralPink,
    onSecondary = Color.White,
    secondaryContainer = CoralPinkSoft,
    onSecondaryContainer = CoralPinkDeep,
    tertiary = SunnyYellow,
    onTertiary = SoftInk,
    tertiaryContainer = SunnyYellowSoft,
    onTertiaryContainer = Color(0xFF7A5900),
    background = CreamBackground,
    onBackground = SoftInk,
    surface = WarmWhite,
    onSurface = SoftInk,
    surfaceVariant = SoftPeachSurface,
    onSurfaceVariant = MutedInk,
    outline = SubtleBorder,
    outlineVariant = Color(0xFFF0E9DB)
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlue,
    onPrimary = Color(0xFF002B48),
    primaryContainer = Color(0xFF12466B),
    onPrimaryContainer = SkyBlueSoft,
    secondary = CoralPink,
    onSecondary = Color(0xFF4A0D1E),
    secondaryContainer = Color(0xFF5D2133),
    onSecondaryContainer = CoralPinkSoft,
    tertiary = SunnyYellow,
    onTertiary = SoftInk,
    tertiaryContainer = Color(0xFF54420A),
    onTertiaryContainer = SunnyYellowSoft,
    background = BedtimeBackground,
    onBackground = BedtimeInk,
    surface = BedtimeSurface,
    onSurface = BedtimeInk,
    surfaceVariant = BedtimeSurfaceVariant,
    onSurfaceVariant = BedtimeMutedInk,
    outline = BedtimeOutline,
    outlineVariant = Color(0xFF33415C)
)

val WordPopShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun WordPopTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = WordPopShapes,
        content = content
    )
}
