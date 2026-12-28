package com.luminachess.coach.coach

import com.luminachess.coach.chess.Move

enum class MoveVerdict(val label: String, val badgeSymbol: String) {
  BRILLIANT("Brilliant Tactic!", "★"),
  GREAT("Great Move!", "✓"),
  GOOD("Solid Move", "✓"),
  INACCURACY("Okay Move — Stronger Option", "!"),
  MISTAKE("Mistake", "?!"),
  BLUNDER("Blunder — Watch Out!", "✕"),
  LESSON_TIP("Coach Spotlight", "✦"),
}

enum class ShadowColor {
  EMERALD,  // Good / great move, safe target, winning square
  AMBER,    // Inaccuracy, center control, strategic zone
  CRIMSON,  // Blunder, hanging piece, check danger, fork target
  SAPPHIRE, // Attacker origin, defender, supporting piece, ray
}

data class SquareHighlight(
  val square: Int,
  val color: ShadowColor,
  val legendLabel: String? = null,
)

data class BoardArrow(
  val from: Int,
  val to: Int,
  val color: ShadowColor,
  val dashed: Boolean = false,
)

data class GhostStep(
  val move: Move,
  val caption: String,
)

data class CoachFeedback(
  val verdict: MoveVerdict,
  val conceptTag: String,
  val moveSan: String,
  val evalLabel: String,
  val evalCpWhite: Int,
  val explanation: String,
  val highlights: List<SquareHighlight>,
  val arrows: List<BoardArrow>,
  val ghostSteps: List<GhostStep> = emptyList(),
  val betterMove: Move? = null,
  val canTryAgain: Boolean = false,
)

enum class CoachingIntensity(val title: String, val subtitle: String) {
  FULL_GUIDE("Full Guide", "Explains every notable move, great plays & mistakes"),
  SMART_COACH("Smart Coach", "Speaks up on great tactics, key moments & blunders"),
  POST_GAME_ONLY("Quiet Mode", "Minimal mid-game feedback; tap Hint anytime"),
}
