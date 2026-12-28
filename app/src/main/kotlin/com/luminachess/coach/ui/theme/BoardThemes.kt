package com.luminachess.coach.ui.theme

import androidx.compose.ui.graphics.Color
import com.luminachess.coach.coach.ShadowColor

enum class BoardTheme(
  val id: String,
  val displayName: String,
  val lightSquare: Color,
  val darkSquare: Color,
  val frameBg: Color,
  val frameBorder: Color,
  val coordDefault: Color,
) {
  WALNUT(
    id = "walnut",
    displayName = "Walnut & Cream",
    lightSquare = Color(0xFFEBD8B7),
    darkSquare = Color(0xFF805536),
    frameBg = Color(0xFF281A10),
    frameBorder = Color(0xFF634127),
    coordDefault = Color(0xFFD7C2A3),
  ),
  SLATE(
    id = "slate",
    displayName = "Midnight Slate",
    lightSquare = Color(0xFFDDE4EF),
    darkSquare = Color(0xFF45597A),
    frameBg = Color(0xFF131A26),
    frameBorder = Color(0xFF334766),
    coordDefault = Color(0xFFAAB8CE),
  ),
  EMERALD(
    id = "emerald",
    displayName = "Tournament Emerald",
    lightSquare = Color(0xFFEAEDD9),
    darkSquare = Color(0xFF4C7852),
    frameBg = Color(0xFF132216),
    frameBorder = Color(0xFF2F5436),
    coordDefault = Color(0xFFBBD3BF),
  ),
  OBSIDIAN(
    id = "obsidian",
    displayName = "Obsidian OLED",
    lightSquare = Color(0xFF565E6D),
    darkSquare = Color(0xFF21252F),
    frameBg = Color(0xFF0B0D12),
    frameBorder = Color(0xFF2E3442),
    coordDefault = Color(0xFF9AA3B5),
  );

  companion object {
    fun byId(id: String?): BoardTheme = entries.firstOrNull { it.id == id } ?: WALNUT
  }
}

object ShadowPalette {
  fun primaryColor(shadow: ShadowColor): Color = when (shadow) {
    ShadowColor.EMERALD -> Color(0xFF22C55E)
    ShadowColor.AMBER -> Color(0xFFF59E0B)
    ShadowColor.CRIMSON -> Color(0xFFEF4444)
    ShadowColor.SAPPHIRE -> Color(0xFF3B82F6)
  }

  fun brightAccent(shadow: ShadowColor): Color = when (shadow) {
    ShadowColor.EMERALD -> Color(0xFF4ADE80)
    ShadowColor.AMBER -> Color(0xFFFBBF24)
    ShadowColor.CRIMSON -> Color(0xFFF87171)
    ShadowColor.SAPPHIRE -> Color(0xFF60A5FA)
  }

  fun cardBg(shadow: ShadowColor): Color = when (shadow) {
    ShadowColor.EMERALD -> Color(0xFF0A2416)
    ShadowColor.AMBER -> Color(0xFF261B08)
    ShadowColor.CRIMSON -> Color(0xFF2B0D12)
    ShadowColor.SAPPHIRE -> Color(0xFF0D1B2E)
  }
}
