package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard

internal object CurriculumPhase4TacticsEndgames {
  val LESSONS: List<CurriculumLesson> = listOf(
    CurriculumLesson(
      id = "te_01_fork",
      code = "17",
      chapterNumber = 17,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "The fork",
      subtitle = "One move, two targets",
      conceptTag = "The fork",
      art = "l17_fork",
      realGameFen = "r1b1kb1r/ppp2ppp/3p1n2/1N2p3/2B1P2q/3P4/PPP2PPP/R1BQK2R w KQkq - 0 7",
      realGameGoal = "Take the pawn on c7 with your knight to attack the king and rook. Then win with the extra material.",
      sparringElo = 950f,
      sparringTemp = 0.85f,
    ),
    CurriculumLesson(
      id = "te_02_pin_skewer",
      code = "18",
      chapterNumber = 18,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "The pin and the skewer",
      subtitle = "Two pieces on one line",
      conceptTag = "Pins and skewers",
      art = "l18_pin",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game. Look for pins and skewers on open lines.",
      sparringElo = 1000f,
      sparringTemp = 0.85f,
    ),
    CurriculumLesson(
      id = "te_03_discovered_defender",
      code = "19",
      chapterNumber = 19,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "Hidden attacks",
      subtitle = "Discovered attacks and removing the guard",
      conceptTag = "Hidden attacks",
      art = "l19_discovered",
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game. Look for hidden checks and pieces with only one guard.",
      sparringElo = 1100f,
      sparringTemp = 0.80f,
    ),
    CurriculumLesson(
      id = "te_04_endgame_mates",
      code = "20",
      chapterNumber = 20,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "Finish with checkmate",
      subtitle = "Two rooks, or queen and king",
      conceptTag = "Finishing with mate",
      art = "l20_endgame",
      realGameFen = "4k3/8/8/8/8/8/R6R/4K3 w - - 0 1",
      realGameGoal = "Use your two rooks to push the black king to the edge, then checkmate.",
      sparringElo = 1000f,
      sparringTemp = 0.80f,
    ),
  )
}
