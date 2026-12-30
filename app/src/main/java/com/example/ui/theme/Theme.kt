package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Cpm2DarkColorScheme =
  darkColorScheme(
    primary = RacingCrimson,
    onPrimary = Color.White,
    primaryContainer = RacingCrimsonContainer,
    onPrimaryContainer = Color(0xFFFFD8D6),
    secondary = NitroCyan,
    onSecondary = Color(0xFF001F24),
    secondaryContainer = NitroCyanContainer,
    onSecondaryContainer = Color(0xFF9DF0FF),
    tertiary = GoldCoin,
    onTertiary = Color(0xFF281D00),
    tertiaryContainer = GoldCoinContainer,
    onTertiaryContainer = Color(0xFFFFE599),
    background = CarbonBlack,
    onBackground = AlabasterText,
    surface = AsphaltDark,
    onSurface = AlabasterText,
    surfaceVariant = GarageSurface,
    onSurfaceVariant = SteelText,
    surfaceContainerLowest = CarbonBlack,
    surfaceContainerLow = AsphaltDark,
    surfaceContainer = GarageSurface,
    surfaceContainerHigh = GarageSurfaceElevated,
    surfaceContainerHighest = Color(0xFF2A3449),
    outline = GarageOutline,
    outlineVariant = GarageOutlineSubtle,
    error = Color(0xFFFF6961),
    onError = Color(0xFF2D0000),
  )

private val Cpm2LightColorScheme =
  lightColorScheme(
    primary = RacingCrimsonDark,
    onPrimary = Color.White,
    secondary = Color(0xFF007A8C),
    onSecondary = Color.White,
    tertiary = Color(0xFFB58500),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightOnText,
    surface = LightSurface,
    onSurface = LightOnText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF475467),
    outline = LightOutline,
  )

val Cpm2Shapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun Cpm2Theme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) Cpm2DarkColorScheme else Cpm2LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = Cpm2Shapes,
    content = content,
  )
}
