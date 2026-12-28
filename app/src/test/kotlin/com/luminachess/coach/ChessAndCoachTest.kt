package com.luminachess.coach

import com.luminachess.coach.ai.DifficultyLevels
import com.luminachess.coach.ai.Maia3Codec
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.chess.TacticalEngine
import com.luminachess.coach.coach.BeginnerCurriculum
import com.luminachess.coach.coach.CurriculumPhase
import com.luminachess.coach.coach.MoveExplainer
import com.luminachess.coach.coach.MoveVerdict
import com.luminachess.coach.coach.ShadowColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessAndCoachTest {

  @Test
  fun initialPositionHas20LegalMoves() {
    val board = ChessBoard.initial()
    assertEquals(20, board.generateLegalMoves().size)
    assertEquals(GameStatus.IN_PROGRESS, board.gameStatus())
  }

  @Test
  fun foolsMateDetectsCheckmate() {
    var board = ChessBoard.initial()
    board = board.makeUciMove("f2f3")!!
    board = board.makeUciMove("e7e5")!!
    board = board.makeUciMove("g2g4")!!
    board = board.makeUciMove("d8h4")!!
    assertEquals(GameStatus.CHECKMATE, board.gameStatus())
    assertTrue(board.isGameOver())
  }

  @Test
  fun stalemateIsDetectedProperly() {
    val board = ChessBoard.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
    assertEquals(GameStatus.STALEMATE, board.gameStatus())
  }

  @Test
  fun maia3CodecVocabAndMirroringAreExact() {
    assertEquals(Maia3Codec.VOCAB_SIZE, Maia3Codec.moveToIndex.size)
    assertEquals("e2e4", SquareUtil.mirrorUci("e7e5"))
    assertEquals("a7a8q", SquareUtil.mirrorUci("a2a1q"))

    val initial = ChessBoard.initial()
    val tokens = Maia3Codec.tokenizeBoard(initial)
    assertEquals(64 * 12, tokens.size)
    // White rook on a1 (sq 0), channel 3 (ROOK)
    assertEquals(1.0f, tokens[0 * 12 + 3], 0.0001f)
    // Black king on e8 (sq 60), channel 11 (BLACK KING)
    assertEquals(1.0f, tokens[60 * 12 + 11], 0.0001f)

    // After 1. e4, Black is to move so board mirrors: Black rook on a8 moves to sq 0 as side-to-move ROOK (channel 3)
    val afterE4 = initial.makeUciMove("e2e4")!!
    assertEquals(PieceColor.BLACK, afterE4.sideToMove)
    val mirroredTokens = Maia3Codec.tokenizeBoard(afterE4)
    assertEquals(1.0f, mirroredTokens[0 * 12 + 3], 0.0001f)
  }

  @Test
  fun tacticalEngineFindsBackRankMateInOne() {
    val board = ChessBoard.fromFen("6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1")
    val best = TacticalEngine.analyzeTopMoves(board, depth = 2, multiPv = 1).firstOrNull()
    assertNotNull(best)
    assertEquals("e1e8", best!!.move.toUci())
  }

  @Test
  fun moveExplainerPraisesOpeningDevelopment() {
    val before = ChessBoard.fromFen("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2")
    val move = before.findLegalMoveByUci("g1f3")!!
    val san = before.toSan(move)
    val after = before.makeMove(move)
    val fb = MoveExplainer.evaluateAndExplain(before, move, after, san)
    assertEquals(MoveVerdict.GREAT, fb.verdict)
    assertTrue(fb.highlights.any { it.square == SquareUtil.fromAlgebraic("f3") && it.color == ShadowColor.EMERALD })
  }

  @Test
  fun moveExplainerFlagsRoyalForkAsBrilliant() {
    val before = ChessBoard.fromFen("r1b1kb1r/ppp2ppp/3p1n2/1N2p3/2B1P2q/3P4/PPP2PPP/R1BQK2R w KQkq - 0 7")
    val move = before.findLegalMoveByUci("b5c7")!!
    val san = before.toSan(move)
    val after = before.makeMove(move)
    val fb = MoveExplainer.evaluateAndExplain(before, move, after, san)
    assertEquals(MoveVerdict.BRILLIANT, fb.verdict)
    assertTrue(fb.highlights.any { it.square == SquareUtil.fromAlgebraic("c7") && it.color == ShadowColor.EMERALD })
    assertTrue(fb.highlights.any { it.square == SquareUtil.fromAlgebraic("e8") && it.color == ShadowColor.CRIMSON })
    assertTrue(fb.highlights.any { it.square == SquareUtil.fromAlgebraic("a8") && it.color == ShadowColor.CRIMSON })
  }

  @Test
  fun tenDifficultyLevelsConfiguredCorrectly() {
    assertEquals(10, DifficultyLevels.ALL.size)
    assertEquals(1, DifficultyLevels.ALL.first().level)
    assertEquals(10, DifficultyLevels.ALL.last().level)
  }

  @Test
  fun all20CurriculumLessonsAndDrillsAre100PercentLegal() {
    assertEquals(20, BeginnerCurriculum.CHAPTERS.size)
    CurriculumPhase.entries.forEach { phase ->
      assertTrue("Phase $phase must have lessons", BeginnerCurriculum.byPhase(phase).isNotEmpty())
    }

    val failures = mutableListOf<String>()
    for (lesson in BeginnerCurriculum.CHAPTERS) {
      if (lesson.goalSummary.isBlank()) failures.add("Lesson ${lesson.chapterNumber} missing goalSummary")
      if (lesson.quickSteps.isEmpty()) failures.add("Lesson ${lesson.chapterNumber} missing quickSteps")
      if (lesson.visualSteps.isEmpty()) failures.add("Lesson ${lesson.chapterNumber} missing visualSteps")
      if (lesson.drills.isEmpty()) failures.add("Lesson ${lesson.chapterNumber} missing drills")

      val realBoard = ChessBoard.fromFen(lesson.realGameFen)
      if (realBoard.generateLegalMoves().isEmpty()) failures.add("${lesson.code} realGameFen has no legal moves")

      lesson.visualSteps.forEachIndexed { idx, step ->
        val b = ChessBoard.fromFen(step.fen)
        if (step.recommendedMoveUci != null) {
          val mv = b.findLegalMoveByUci(step.recommendedMoveUci)
          if (mv == null) {
            failures.add("${lesson.code} visual step ${idx + 1} (${step.stepTitle}) move '${step.recommendedMoveUci}' ILLEGAL on ${step.fen}")
          }
        }
      }

      for (drill in lesson.drills) {
        val b = ChessBoard.fromFen(drill.fen)
        if (drill.acceptedMovesUci.isEmpty()) failures.add("${drill.id} has no accepted moves")
        for (uci in drill.acceptedMovesUci) {
          val mv = b.findLegalMoveByUci(uci)
          if (mv == null) {
            failures.add("${lesson.code} drill ${drill.id} move '$uci' ILLEGAL on ${drill.fen}")
          } else if (drill.requireCheckmate) {
            val after = b.makeMove(mv)
            if (after.gameStatus() != GameStatus.CHECKMATE) {
              failures.add("${lesson.code} drill ${drill.id} move '$uci' did NOT deliver CHECKMATE (status=${after.gameStatus()})")
            }
          }
        }
      }
    }
    assertTrue("Curriculum validation failures:\n${failures.joinToString("\n")}", failures.isEmpty())
  }
}
