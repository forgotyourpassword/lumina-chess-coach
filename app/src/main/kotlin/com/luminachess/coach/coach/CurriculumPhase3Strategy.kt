package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard

internal object CurriculumPhase3Strategy {
  val LESSONS: List<CurriculumLesson> = listOf(
    CurriculumLesson(
      id = "bs_01_opening_preflight",
      code = "13",
      chapterNumber = 13,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Start a game well",
      subtitle = "Center, knights, bishops, castle",
      conceptTag = "Opening habits",
      art = "l13_opening",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game. Fight for the center, bring out your knights and bishops, then castle.",
      sparringElo = 800f,
      sparringTemp = 1.00f,
    ),
    CurriculumLesson(
      id = "bs_02_refute_traps",
      code = "14",
      chapterNumber = 14,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Stop the four-move mate",
      subtitle = "Beat Scholar's mate as Black",
      conceptTag = "Early traps",
      art = "l14_trap",
      realGameFen = "r1bqk2r/pppp1pbp/2n2np1/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR w KQkq - 4 5",
      realGameGoal = "Play on from this opening position against Maia.",
      sparringElo = 850f,
      sparringTemp = 0.95f,
    ),
    CurriculumLesson(
      id = "bs_03_cca_checklist",
      code = "15",
      chapterNumber = 15,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Four questions before a move",
      subtitle = "A short check that stops blunders",
      conceptTag = "Four questions",
      art = "l15_scan",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game. Ask the four questions before every move.",
      sparringElo = 850f,
      sparringTemp = 0.95f,
    ),
    CurriculumLesson(
      id = "bs_04_winning_strategy",
      code = "16",
      chapterNumber = 16,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Win when you are ahead",
      subtitle = "Trade pieces and use the seventh rank",
      conceptTag = "Winning when ahead",
      art = "l16_seventh",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game. Win material, trade pieces and use the open files.",
      sparringElo = 950f,
      sparringTemp = 0.90f,
    ),
  )
}
