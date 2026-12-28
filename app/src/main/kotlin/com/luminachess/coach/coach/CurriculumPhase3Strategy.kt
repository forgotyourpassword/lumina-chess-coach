package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard

internal object CurriculumPhase3Strategy {
  val LESSONS: List<CurriculumLesson> = listOf(
    CurriculumLesson(
      id = "bs_01_opening_preflight",
      code = "13",
      chapterNumber = 13,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "The Golden Opening Blueprint",
      subtitle = "Outplay beginners in the first 10 moves using 4 simple habits—zero memorization needed.",
      conceptTag = "Opening Strategy",
      art = "l13_opening",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Complete all 4 Golden Opening steps within your first 10 moves against Maia (~800)!",
      sparringElo = 800f,
      sparringTemp = 1.00f,
    ),
    CurriculumLesson(
      id = "bs_02_refute_traps",
      code = "14",
      chapterNumber = 14,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Crushing Beginner Traps (Scholar's Mate)",
      subtitle = "Stop early Queen attacks (2.Qh5 / 3.Bc4) cold—and turn their trap into YOUR win!",
      conceptTag = "Beat Early Traps",
      art = "l14_trap",
      realGameFen = "r1bqk2r/pppp1pbp/2n2np1/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR w KQkq - 4 5",
      realGameGoal = "Play out a realistic middlegame against Maia (~850)!",
      sparringElo = 850f,
      sparringTemp = 0.95f,
    ),
    CurriculumLesson(
      id = "bs_03_cca_checklist",
      code = "15",
      chapterNumber = 15,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "The 4-Step Blunder-Proof Habit (CCA)",
      subtitle = "The 5-second mental scan that stops free giveaways and spots opponent mistakes.",
      conceptTag = "CCA Habit",
      art = "l15_scan",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—use your CCA scan to keep every piece safe!",
      sparringElo = 850f,
      sparringTemp = 0.95f,
    ),
    CurriculumLesson(
      id = "bs_04_winning_strategy",
      code = "16",
      chapterNumber = 16,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Winning Strategy: Smart Trades & 7th Rank",
      subtitle = "Trade pieces when you're ahead, keep your pawns, and invade with your Rooks!",
      conceptTag = "Winning Strategy",
      art = "l16_seventh",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game against Maia (~950)—win material, trade down, and dominate open files!",
      sparringElo = 950f,
      sparringTemp = 0.90f,
    ),
  )
}
