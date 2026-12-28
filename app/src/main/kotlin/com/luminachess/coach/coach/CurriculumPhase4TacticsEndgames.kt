package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard

internal object CurriculumPhase4TacticsEndgames {
  val LESSONS: List<CurriculumLesson> = listOf(
    CurriculumLesson(
      id = "te_01_fork",
      code = "17",
      chapterNumber = 17,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "The Fork (Double Attack)",
      subtitle = "Attack two enemy pieces at once—your opponent can only save one!",
      conceptTag = "Fork Tactic",
      art = "l17_fork",
      realGameFen = "r1b1kb1r/ppp2ppp/3p1n2/1N2p3/2B1P2q/3P4/PPP2PPP/R1BQK2R w KQkq - 0 7",
      realGameGoal = "Play Nxc7+ and convert your extra Rook into a win against Maia (~950)!",
      sparringElo = 950f,
      sparringTemp = 0.85f,
    ),
    CurriculumLesson(
      id = "te_02_pin_skewer",
      code = "18",
      chapterNumber = 18,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "The Pin & The Skewer",
      subtitle = "Freeze pieces stuck in front of the King (Pin) or X-ray right through the King (Skewer).",
      conceptTag = "Pins & Skewers",
      art = "l18_pin",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game against Maia (~1000)—hunt for Pins & Skewers on open lines!",
      sparringElo = 1000f,
      sparringTemp = 0.85f,
    ),
    CurriculumLesson(
      id = "te_03_discovered_defender",
      code = "19",
      chapterNumber = 19,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "Discovered Attacks & Removing the Guard",
      subtitle = "Unleash sneaky hidden checks and knock out the single defender holding your opponent together.",
      conceptTag = "Sneaky Tactics",
      art = "l19_discovered",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game against Maia (~1100)—look for hidden checks and lone defenders!",
      sparringElo = 1100f,
      sparringTemp = 0.80f,
    ),
    CurriculumLesson(
      id = "te_04_endgame_mates",
      code = "20",
      chapterNumber = 20,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "Easy Endgames: Ladder & Queen Box Mate",
      subtitle = "Two foolproof ways to checkmate a lone King every single time without stalemate!",
      conceptTag = "Winning Endgames",
      art = "l20_endgame",
      realGameFen = "4k3/8/8/8/8/8/R6R/4K3 w - - 0 1",
      realGameGoal = "Try rolling Black's King to the edge with the Two-Rook Ladder Mate!",
      sparringElo = 1000f,
      sparringTemp = 0.80f,
    ),
  )
}
