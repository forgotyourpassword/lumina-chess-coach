package com.luminachess.coach.coach

enum class CurriculumPhase(
  val phaseNumber: Int,
  val label: String,
  val title: String,
  val subtitle: String,
) {
  GROUND_SCHOOL(
    phaseNumber = 1,
    label = "Part 1",
    title = "Meet the Board & Pieces",
    subtitle = "Learn the board coordinates and how every single piece moves and captures.",
  ),
  COMBAT_FUNDAMENTALS(
    phaseNumber = 2,
    label = "Part 2",
    title = "Smart Captures, Check & Special Moves",
    subtitle = "Learn piece values, defending, escaping check, checkmate, castling, and stalemate.",
  ),
  BEGINNER_STRATEGY(
    phaseNumber = 3,
    label = "Part 3",
    title = "Winning Habits Against Beginners",
    subtitle = "Beat beginner opponents with strong openings, trap defense, blunder checks, and smart trades.",
  ),
  TACTICS_AND_ENDGAMES(
    phaseNumber = 4,
    label = "Part 4",
    title = "Cool Tactics & Winning Endgames",
    subtitle = "Win pieces with forks, pins, and skewers, then checkmate cleanly every time.",
  ),
}

enum class TipKind(val label: String) {
  WATCH_OUT("Watch Out"),
  PRO_TIP("Smart Tip"),
  REMEMBER("Good to Know"),
}

data class LessonTip(
  val kind: TipKind,
  val text: String,
)

data class CommonMistake(
  val mistake: String,
  val whyItHurts: String,
  val doThisInstead: String,
)

/**
 * One interactive step in a lesson's visual walkthrough.
 * Shows the exact board position, highlights which move to make, and explains why.
 */
data class VisualArgumentStep(
  val stepTitle: String,
  val fen: String,
  val recommendedMoveUci: String? = null,
  val argumentText: String,
  val highlights: List<SquareHighlight>,
  val arrows: List<BoardArrow>,
)

/**
 * Playable hands-on puzzle inside a lesson where the learner executes the right move.
 */
data class InteractiveDrill(
  val id: String,
  val prompt: String,
  val fen: String,
  val acceptedMovesUci: Set<String>,
  val hintText: String,
  val hintHighlights: List<SquareHighlight>,
  val hintArrows: List<BoardArrow>,
  val successExplanation: String,
  val wrongMoveGuidance: String,
  val requireCheckmate: Boolean = false,
)

data class CurriculumLesson(
  val id: String,
  val code: String,          // e.g. "1", "2", ..., "20"
  val chapterNumber: Int,    // 1..20
  val phase: CurriculumPhase,
  val title: String,
  val subtitle: String,
  val conceptTag: String,
  // Crystal-clear, approachable written teaching (short active-voice sentences)
  val goalSummary: String,
  val tips: List<LessonTip>,
  val explanationParagraphs: List<String>,
  val quickSteps: List<String>,
  val commonMistakes: List<CommonMistake>,
  // Interactive Visual Walkthrough ("See It Live")
  val visualSteps: List<VisualArgumentStep>,
  // Interactive Playable Puzzles ("Try It!")
  val drills: List<InteractiveDrill>,
  // Coached Real Game Transition
  val realGameFen: String,
  val realGameGoal: String,
  val sparringElo: Float,
  val sparringTemp: Float,
)
