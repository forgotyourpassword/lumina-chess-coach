package com.luminachess.coach.coach

enum class CurriculumPhase(
  val phaseNumber: Int,
  val code: String,
  val title: String,
  val subtitle: String,
) {
  GROUND_SCHOOL(
    phaseNumber = 1,
    code = "PHASE I",
    title = "Ground School: Board & Pieces",
    subtitle = "Master the coordinate grid and exact flight rules of all 6 chess pieces.",
  ),
  COMBAT_FUNDAMENTALS(
    phaseNumber = 2,
    code = "PHASE II",
    title = "Combat Fundamentals",
    subtitle = "Master captures, piece values, protection, check escapes, checkmate, and special rules.",
  ),
  BEGINNER_STRATEGY(
    phaseNumber = 3,
    code = "PHASE III",
    title = "Winning Strategy vs. Beginners",
    subtitle = "Outplay novices with disciplined openings, anti-trap defense, CCA checklists, and clean trades.",
  ),
  TACTICS_AND_ENDGAMES(
    phaseNumber = 4,
    code = "PHASE IV",
    title = "Decisive Tactics & Endgame Conversion",
    subtitle = "Win material with forks, pins, skewers, and close out every won game cleanly.",
  ),
}

enum class NoticeSeverity(val prefix: String) {
  WARNING("WARNING"),
  CAUTION("CAUTION"),
  NOTE("NOTE"),
}

data class AviationNotice(
  val severity: NoticeSeverity,
  val text: String,
)

data class CommonErrorEntry(
  val error: String,
  val consequence: String,
  val correctiveAction: String,
)

/**
 * One interactive frame in a lesson's step-by-step Visual Proof.
 * Shows the exact board position, which move should be made (via shadows + arrows),
 * and the crisp aviation-style written argument explaining WHY.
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
 * Hands-on interactive drill where the user physically executes the correct move
 * on the board and receives immediate shadow-highlighted feedback.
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
  val code: String,          // e.g. "GS-01", "CF-03", "BS-02", "TE-04"
  val chapterNumber: Int,    // 1..20
  val phase: CurriculumPhase,
  val title: String,
  val subtitle: String,
  val conceptTag: String,
  // Aviation-Standard Written Briefing (ASD-STE100 / FAA Handbook Format)
  val objective: String,
  val completionStandard: String,
  val notices: List<AviationNotice>,
  val briefingParagraphs: List<String>,
  val procedureSteps: List<String>,
  val commonErrors: List<CommonErrorEntry>,
  // Multi-Step Visual Proof ("Argue Visually on the Board")
  val visualSteps: List<VisualArgumentStep>,
  // Hands-On Interactive Drills (Execute the moves yourself!)
  val drills: List<InteractiveDrill>,
  // Coached Real Game Transition
  val realGameFen: String,
  val realGameGoal: String,
  val sparringElo: Float,
  val sparringTemp: Float,
)
