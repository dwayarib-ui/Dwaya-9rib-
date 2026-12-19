package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = NightNavy,
    onSecondary = Color.White,
    secondaryContainer = NightNavyContainer,
    onSecondaryContainer = NightNavy,
    tertiary = WhatsAppGreen,
    onTertiary = Color.White,
    background = MintWhiteBackground,
    onBackground = InkPrimary,
    surface = PureWhiteSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftSageVariant,
    onSurfaceVariant = InkSecondary,
    outline = CrispBorder,
    outlineVariant = CrispBorder,
    error = DutyRed,
    onError = Color.White,
    errorContainer = DutyRedContainer,
    onErrorContainer = EmergencyText,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = OnEmeraldDarkPrimary,
    primaryContainer = EmeraldPrimaryDark,
    onPrimaryContainer = EmeraldContainer,
    secondary = Color(0xFFAEC6EB),
    onSecondary = NightNavy,
    secondaryContainer = Color(0xFF1B2B42),
    onSecondaryContainer = NightNavyContainer,
    tertiary = WhatsAppGreen,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = Color(0xFFE5F0EB),
    surface = DarkSurface,
    onSurface = Color(0xFFE5F0EB),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFA9BFB5),
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFF28B82),
    onError = Color(0xFF601410),
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun Dwaya9ribTheme(
  // Keep clean green pharmacy light palette by default to match brief
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
