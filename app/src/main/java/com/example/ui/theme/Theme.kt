package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CollegeLightColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = Color.White,
    primaryContainer = LightBlueContainer,
    onPrimaryContainer = DeepNavy,
    secondary = RoyalBlue,
    onSecondary = Color.White,
    secondaryContainer = SoftIceBlue,
    onSecondaryContainer = RoyalBlue,
    tertiary = SkyAzure,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0369A1),
    background = SlateSurface,
    onBackground = InkNavy,
    surface = CardWhite,
    onSurface = InkNavy,
    surfaceVariant = SoftIceBlue,
    onSurfaceVariant = SlateMuted,
    outline = BorderBlueTint,
    outlineVariant = Color(0xFFCBD5E1),
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonError
)

private val CollegeDarkColorScheme = darkColorScheme(
    primary = LightAzure,
    onPrimary = MidnightNavy,
    primaryContainer = DeepNavy,
    onPrimaryContainer = SoftSky,
    secondary = SkyAzure,
    onSecondary = MidnightNavy,
    secondaryContainer = DarkNavyElevated,
    onSecondaryContainer = SoftSky,
    tertiary = GoldAccent,
    onTertiary = MidnightNavy,
    background = DarkNavyBg,
    onBackground = Color(0xFFF1F5F9),
    surface = DarkNavySurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = DarkNavyElevated,
    onSurfaceVariant = CoolGray,
    outline = Color(0xFF283B66),
    error = Color(0xFFF87171),
    onError = MidnightNavy
)

val CollegeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BasicsCollegeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CollegeDarkColorScheme else CollegeLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CollegeTypography,
        shapes = CollegeShapes,
        content = content
    )
}
