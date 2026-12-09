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
import com.example.model.ThemePreference

private val LightColorScheme =
  lightColorScheme(
    primary = SaffronTerracotta,
    onPrimary = Color.White,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = DeepTerracotta,
    secondary = PeacockTeal,
    onSecondary = Color.White,
    secondaryContainer = PeacockContainer,
    onSecondaryContainer = Color(0xFF003730),
    tertiary = RoyalPlum,
    onTertiary = Color.White,
    tertiaryContainer = PlumContainer,
    onTertiaryContainer = Color(0xFF311B92),
    background = WarmIvoryBackground,
    onBackground = CharcoalInk,
    surface = WarmPaperSurface,
    onSurface = CharcoalInk,
    surfaceVariant = WarmSandVariant,
    onSurfaceVariant = MutedStone,
    outline = WarmOutline,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkSaffron,
    onPrimary = Color(0xFF3D1400),
    primaryContainer = DarkSaffronContainer,
    onPrimaryContainer = Color(0xFFFFDBD0),
    secondary = DarkPeacock,
    onSecondary = Color(0xFF003730),
    secondaryContainer = Color(0xFF004F45),
    onSecondaryContainer = Color(0xFFB2DFDB),
    tertiary = DarkPlum,
    onTertiary = Color(0xFF381E72),
    tertiaryContainer = Color(0xFF4A2570),
    onTertiaryContainer = Color(0xFFEDE7F6),
    background = DarkEspressoBackground,
    onBackground = WarmCreamInk,
    surface = DarkSurface,
    onSurface = WarmCreamInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedStone,
    outline = DarkOutline,
  )

private val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
  )

@Composable
fun isDarkThemeActive(themePreference: ThemePreference): Boolean =
  when (themePreference) {
    ThemePreference.SYSTEM -> isSystemInDarkTheme()
    ThemePreference.LIGHT -> false
    ThemePreference.DARK -> true
  }

@Composable
fun UtsavCalendarTheme(
  themePreference: ThemePreference = ThemePreference.SYSTEM,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (isDarkThemeActive(themePreference)) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    shapes = AppShapes,
    typography = Typography,
    content = content,
  )
}
