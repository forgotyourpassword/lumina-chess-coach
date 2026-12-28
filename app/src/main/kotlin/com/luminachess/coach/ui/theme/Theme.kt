package com.luminachess.coach.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LuminaDarkColorScheme = darkColorScheme(
  primary = Color(0xFF34D399),
  onPrimary = Color(0xFF052E1C),
  primaryContainer = Color(0xFF0E3A28),
  onPrimaryContainer = Color(0xFFA7F3D0),
  secondary = Color(0xFF60A5FA),
  onSecondary = Color(0xFF08203E),
  secondaryContainer = Color(0xFF152946),
  onSecondaryContainer = Color(0xFFBFDBFE),
  tertiary = Color(0xFFFBBF24),
  onTertiary = Color(0xFF332100),
  background = Color(0xFF0B0E14),
  onBackground = Color(0xFFF3F4F6),
  surface = Color(0xFF121620),
  onSurface = Color(0xFFF3F4F6),
  surfaceVariant = Color(0xFF1A202E),
  onSurfaceVariant = Color(0xFF9CA3AF),
  outline = Color(0xFF2A3244),
  outlineVariant = Color(0xFF1F2534),
  error = Color(0xFFF87171),
  onError = Color(0xFF3B090C),
)

@Composable
fun LuminaChessCoachTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = LuminaDarkColorScheme,
    typography = Typography,
    content = content,
  )
}
