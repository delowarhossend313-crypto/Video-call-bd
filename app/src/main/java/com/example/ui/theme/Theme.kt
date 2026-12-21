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

private val LightColorScheme = lightColorScheme(
  primary = BrandBlue,
  onPrimary = Color.White,
  primaryContainer = BrandBlueLight,
  onPrimaryContainer = BrandBlueDark,
  secondary = BrandSky,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFE3F2FF),
  onSecondaryContainer = Color(0xFF063B7A),
  tertiary = BrandTeal,
  onTertiary = Color.White,
  background = LightBackground,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
  outlineVariant = Color(0xFFE5ECF6),
  error = BrandRed,
  onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
  primary = BrandSky,
  onPrimary = Color(0xFF00214D),
  primaryContainer = DarkPrimaryContainer,
  onPrimaryContainer = Color(0xFFCDE5FF),
  secondary = BrandTeal,
  onSecondary = Color(0xFF002A33),
  secondaryContainer = Color(0xFF0D3B4C),
  onSecondaryContainer = Color(0xFFB3EEFA),
  tertiary = BrandGreen,
  onTertiary = Color(0xFF002916),
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  outlineVariant = Color(0xFF202F4A),
  error = Color(0xFFFF6B6B),
  onError = Color(0xFF3E0000),
)

val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun VideoCallBdTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  isBengali: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = appTypography(isBengali),
    shapes = AppShapes,
    content = content,
  )
}
