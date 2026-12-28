package com.luminachess.coach.board

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Piece
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.ui.board.BUMP_REACH
import com.luminachess.coach.ui.board.Capture
import com.luminachess.coach.ui.board.KNIGHT_MILLIS
import com.luminachess.coach.ui.board.MoveMotion
import com.luminachess.coach.ui.board.SLIDE_MILLIS
import com.luminachess.coach.ui.board.Slide
import com.luminachess.coach.ui.board.bumpSample
import com.luminachess.coach.ui.board.captureProgress
import com.luminachess.coach.ui.board.motionFor
import com.luminachess.coach.ui.board.motionSample
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun sq(name: String) = SquareUtil.fromAlgebraic(name)

private fun motion(fen: String, uci: String): MoveMotion {
  val board = ChessBoard.fromFen(fen)
  val move = board.findLegalMoveByUci(uci)!!
  return motionFor(board.makeMove(move), move)!!
}

private val whiteKing = Piece(PieceType.KING, PieceColor.WHITE)
private val whiteRook = Piece(PieceType.ROOK, PieceColor.WHITE)
private val whitePawn = Piece(PieceType.PAWN, PieceColor.WHITE)

class MotionTest {

  private val castlingFen = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1"

  @Test
  fun castlingShortMovesKingAndRook() {
    assertEquals(
      listOf(Slide(whiteKing, sq("e1"), sq("g1")), Slide(whiteRook, sq("h1"), sq("f1"))),
      motion(castlingFen, "e1g1").slides,
    )
  }

  @Test
  fun castlingLongMovesKingAndRook() {
    assertEquals(
      listOf(Slide(whiteKing, sq("e1"), sq("c1")), Slide(whiteRook, sq("a1"), sq("d1"))),
      motion(castlingFen, "e1c1").slides,
    )
  }

  @Test
  fun blackCastlesOnItsOwnRank() {
    val slides = motion("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1", "e8g8").slides
    assertEquals(sq("h8"), slides[1].from)
    assertEquals(sq("f8"), slides[1].to)
  }

  @Test
  fun enPassantRemovesThePawnBesideTheOneThatMoves() {
    val result = motion("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1", "e5d6")
    assertEquals(Capture(Piece(PieceType.PAWN, PieceColor.BLACK), sq("d5")), result.capture)
    assertEquals(listOf(Slide(whitePawn, sq("e5"), sq("d6"))), result.slides)
  }

  @Test
  fun promotionSlidesAPawnAndSwapsOnLanding() {
    val result = motion("8/P3k3/8/8/8/8/8/4K3 w - - 0 1", "a7a8q")
    assertEquals(whitePawn, result.slides.single().piece)
    assertEquals(Piece(PieceType.QUEEN, PieceColor.WHITE), result.promotion)
    assertNull(result.capture)
  }

  @Test
  fun aCaptureNamesThePieceThatGoes() {
    val result = motion("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1", "e4d5")
    assertEquals(Capture(Piece(PieceType.PAWN, PieceColor.BLACK), sq("d5")), result.capture)
  }

  @Test
  fun knightsArcAndTakeLonger() {
    val knight = motion("4k3/8/8/8/8/8/8/1N2K3 w - - 0 1", "b1c3")
    assertTrue(knight.knightArc)
    assertEquals(KNIGHT_MILLIS, knight.durationMillis)
    val king = motion(castlingFen, "e1g1")
    assertFalse(king.knightArc)
    assertEquals(SLIDE_MILLIS, king.durationMillis)

    assertTrue(motionSample(0.5f, knightArc = true).rise > 0.5f)
    assertTrue(motionSample(0.5f, knightArc = false).rise < 0.2f)
    for (arc in listOf(true, false)) {
      assertEquals(0f, motionSample(0f, arc).travel, 0.001f)
      assertEquals(1f, motionSample(1f, arc).travel, 0.001f)
      assertEquals(0f, motionSample(1f, arc).rise, 0.001f)
    }
  }

  @Test
  fun aCapturedPieceStandsUntilTheOtherArrives() {
    assertEquals(0f, captureProgress(0.3f), 0.001f)
    assertEquals(1f, captureProgress(1f), 0.001f)
  }

  @Test
  fun aBumpGoesPartOfTheWayShakesAndReturns() {
    assertEquals(0f, bumpSample(0f, BUMP_REACH).along, 0.001f)
    assertFalse(bumpSample(0.1f, BUMP_REACH).marked)
    val shaking = bumpSample(0.35f, BUMP_REACH)
    assertEquals(BUMP_REACH, shaking.along, 0.001f)
    assertTrue(shaking.marked)
    assertTrue(kotlin.math.abs(shaking.shake) > 0f)
    val home = bumpSample(1f, BUMP_REACH)
    assertEquals(0f, home.along, 0.001f)
    assertEquals(0f, home.shake, 0.001f)
    assertTrue(home.marked)
  }
}
