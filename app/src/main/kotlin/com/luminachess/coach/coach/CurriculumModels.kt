package com.luminachess.coach.coach

/** The four parts of the course. [art] is the drawable name of the part's header picture. */
enum class CurriculumPhase(
  val phaseNumber: Int,
  val label: String,
  val title: String,
  val subtitle: String,
  val art: String,
) {
  GROUND_SCHOOL(
    phaseNumber = 1,
    label = "Part 1",
    title = "Meet the Board & Pieces",
    subtitle = "Learn the board coordinates and how every single piece moves and captures.",
    art = "p1_pieces",
  ),
  COMBAT_FUNDAMENTALS(
    phaseNumber = 2,
    label = "Part 2",
    title = "Smart Captures, Check & Special Moves",
    subtitle = "Learn piece values, defending, escaping check, checkmate, castling, and stalemate.",
    art = "p2_captures",
  ),
  BEGINNER_STRATEGY(
    phaseNumber = 3,
    label = "Part 3",
    title = "Winning Habits Against Beginners",
    subtitle = "Beat beginner opponents with strong openings, trap defense, blunder checks, and smart trades.",
    art = "p3_habits",
  ),
  TACTICS_AND_ENDGAMES(
    phaseNumber = 4,
    label = "Part 4",
    title = "Cool Tactics & Winning Endgames",
    subtitle = "Win pieces with forks, pins, and skewers, then checkmate cleanly every time.",
    art = "p4_tactics",
  ),
}

/**
 * One lesson's place in the course and its coached game. The lesson's steps live in assets/lessons/[id].json
 * (see [LessonDeck]).
 */
data class CurriculumLesson(
  val id: String,
  val code: String,          // e.g. "1", "2", ..., "20"
  val chapterNumber: Int,    // 1..20
  val phase: CurriculumPhase,
  val title: String,
  val subtitle: String,
  val conceptTag: String,
  val art: String,           // drawable name of the opener picture
  // Coached Real Game Transition
  val realGameFen: String,
  val realGameGoal: String,
  val sparringElo: Float,
  val sparringTemp: Float,
)
