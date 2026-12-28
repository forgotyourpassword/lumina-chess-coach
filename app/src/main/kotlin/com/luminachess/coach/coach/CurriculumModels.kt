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
    title = "Meet the pieces",
    subtitle = "The board, and how each piece moves",
    art = "p1_pieces",
  ),
  COMBAT_FUNDAMENTALS(
    phaseNumber = 2,
    label = "Part 2",
    title = "Captures, check and special rules",
    subtitle = "What to take, what to save, and how games end",
    art = "p2_captures",
  ),
  BEGINNER_STRATEGY(
    phaseNumber = 3,
    label = "Part 3",
    title = "Good habits",
    subtitle = "Start well, stay safe and use a lead",
    art = "p3_habits",
  ),
  TACTICS_AND_ENDGAMES(
    phaseNumber = 4,
    label = "Part 4",
    title = "Tactics and endgames",
    subtitle = "Win material, then finish the game",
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
