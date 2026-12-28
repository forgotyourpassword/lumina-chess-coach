package com.luminachess.coach.ui.theme

import androidx.compose.ui.graphics.Color

/** Every colour of the lesson list and the lesson player. Board squares come from [BoardTheme]. */
object LessonColors {
  val page = Color(0xFF0B0E14)
  val card = Color(0xFF151B27)
  val cardRaised = Color(0xFF1F2838)
  val stage = Color(0xFF111723)

  val text = Color(0xFFF5F7FA)
  val textMuted = Color(0xFFAEB8C8)
  val track = Color(0xFF2B3448)

  val accent = Color(0xFF34D399)
  val onAccent = Color(0xFF042214)
  val accentSoft = Color(0xFF0F3526)

  val info = Color(0xFF7DB4FB)
  val hint = Color(0xFFFBBF24)
  val hintSoft = Color(0xFF33270B)
  val wrong = Color(0xFFF87171)
  val wrongSoft = Color(0xFF3A171B)

  /** The balance in a scale step: the panel behind it, the light behind its pieces and its wood. */
  val scaleTop = Color(0xFF6B7794)
  val scaleBottom = Color(0xFF2E374B)
  val scaleGlow = Color(0x80FFF1D2)
  val beam = Color(0xFFD9BC8C)
  val stand = Color(0xFF8D6B46)
  val pan = Color(0xFFB8915F)

  /** One colour for each of the four parts. */
  fun part(phaseNumber: Int): Color = when (phaseNumber) {
    1 -> Color(0xFF7DB4FB)
    2 -> Color(0xFFFBBF24)
    3 -> Color(0xFF34D399)
    else -> Color(0xFFF9859A)
  }
}
