package com.luminachess.coach.board

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.Mark
import com.luminachess.coach.ui.board.ArrowSpec
import com.luminachess.coach.ui.board.Escape
import com.luminachess.coach.ui.board.attackText
import com.luminachess.coach.ui.board.defendText
import com.luminachess.coach.ui.board.describePosition
import com.luminachess.coach.ui.board.describeSquare
import com.luminachess.coach.ui.board.escapeMap
import com.luminachess.coach.ui.board.parseArrow
import com.luminachess.coach.ui.board.parseSquare
import com.luminachess.coach.ui.board.rayFor
import com.luminachess.coach.ui.board.reachTargets
import com.luminachess.coach.ui.board.tallyFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun sq(name: String) = SquareUtil.fromAlgebraic(name)

private fun squares(vararg names: String) = names.map { sq(it) }.toSet()

class OverlaysTest {

  @Test
  fun knightReachesEightSquaresInTheCentre() {
    val board = ChessBoard.fromFen("4k3/8/8/8/4N3/8/8/4K3 w - - 0 1")
    val reach = reachTargets(board, sq("e4"))
    assertEquals(8, reach.size)
    assertEquals(squares("c3", "c5", "d2", "d6", "f2", "f6", "g3", "g5"), reach.map { it.square }.toSet())
  }

  @Test
  fun knightReachesTwoSquaresFromTheCorner() {
    val board = ChessBoard.fromFen("4k3/8/8/8/8/8/8/N3K3 w - - 0 1")
    assertEquals(squares("b3", "c2"), reachTargets(board, sq("a1")).map { it.square }.toSet())
  }

  @Test
  fun reachIsTheSameWhenItIsTheOtherSidesTurn() {
    val board = ChessBoard.fromFen("4k3/8/8/8/4N3/8/8/4K3 b - - 0 1")
    assertEquals(8, reachTargets(board, sq("e4")).size)
  }

  @Test
  fun reachLightsNearestSquaresFirst() {
    val board = ChessBoard.fromFen("4k3/8/8/8/3R4/8/8/6K1 w - - 0 1")
    val reach = reachTargets(board, sq("d4"))
    assertEquals(14, reach.size)
    val distances = reach.map {
      maxOf(
        kotlin.math.abs(SquareUtil.fileOf(it.square) - 3),
        kotlin.math.abs(SquareUtil.rankOf(it.square) - 3),
      )
    }
    assertEquals(distances.sorted(), distances)
    assertEquals(sq("d5"), reach.first().square)
  }

  @Test
  fun promotionSquareIsCountedOnce() {
    val board = ChessBoard.fromFen("8/P3k3/8/8/8/8/8/4K3 w - - 0 1")
    assertEquals(listOf(sq("a8")), reachTargets(board, sq("a7")).map { it.square })
  }

  @Test
  fun tallyCountsOnlyDirectLines() {
    // The d1 rook stands behind the d2 rook, so it does not count until d2 moves away.
    val board = ChessBoard.fromFen("4k3/8/2p5/3p4/8/8/3R4/3RK3 w - - 0 1")
    val tally = tallyFor(board, sq("d5"))
    assertEquals(listOf(sq("d2")), tally.attackers)
    assertEquals(listOf(sq("c6")), tally.defenders)

    val after = board.makeUciMove("d2a2")!!
    assertEquals(listOf(sq("d1")), tallyFor(after, sq("d5")).attackers)
  }

  @Test
  fun tallyWordsReadAsACount() {
    assertEquals("2 attack", attackText(2))
    assertEquals("1 attacks", attackText(1))
    assertEquals("1 defends", defendText(1))
    assertEquals("0 defend", defendText(0))
  }

  @Test
  fun escapeMapOnABackRankMate() {
    val board = ChessBoard.fromFen("3R2k1/5ppp/8/8/8/8/8/6K1 b - - 0 1")
    assertEquals(GameStatus.CHECKMATE, board.gameStatus())
    val map = escapeMap(board)!!
    assertEquals(sq("g8"), map.king)
    assertEquals(5, map.squares.size)
    assertEquals(Escape.ATTACKED, map.squares[sq("f8")])
    // h8 is hidden from the rook only by the king itself.
    assertEquals(Escape.ATTACKED, map.squares[sq("h8")])
    for (name in listOf("f7", "g7", "h7")) assertEquals(Escape.OWN_PIECE, map.squares[sq(name)])
    assertEquals(0, map.count(Escape.OPEN))
  }

  @Test
  fun escapeMapOnASmotheredMate() {
    val board = ChessBoard.fromFen("6rk/5Npp/8/8/8/8/8/6K1 b - - 0 1")
    assertEquals(GameStatus.CHECKMATE, board.gameStatus())
    val map = escapeMap(board)!!
    assertEquals(3, map.squares.size)
    assertEquals(3, map.count(Escape.OWN_PIECE))
  }

  @Test
  fun escapeMapOnAStalemate() {
    val board = ChessBoard.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
    assertEquals(GameStatus.STALEMATE, board.gameStatus())
    val map = escapeMap(board)!!
    assertEquals(3, map.count(Escape.ATTACKED))
    assertEquals(0, map.count(Escape.OPEN))
  }

  @Test
  fun escapeMapTellsGuardedPiecesFromLooseOnes() {
    // The f6 pawn guards the queen on g7, so the king may not take it. Without the pawn it may.
    val guarded = escapeMap(ChessBoard.fromFen("7k/6Q1/5P2/8/8/8/8/6K1 b - - 0 1"))!!
    assertEquals(Escape.ATTACKED, guarded.squares[sq("g7")])
    val loose = escapeMap(ChessBoard.fromFen("7k/6Q1/8/8/8/8/8/6K1 b - - 0 1"))!!
    assertEquals(Escape.OPEN, loose.squares[sq("g7")])
  }

  @Test
  fun rayNamesTheFrontAndBackPieces() {
    val pin = rayFor(ChessBoard.fromFen("4k3/4n3/8/8/8/8/8/4R1K1 w - - 0 1"), "e1e8")!!
    assertEquals(listOf("e2", "e3", "e4", "e5", "e6", "e7", "e8").map { sq(it) }, pin.squares)
    assertEquals(sq("e7"), pin.front)
    assertEquals(sq("e8"), pin.back)

    val diagonal = rayFor(ChessBoard.fromFen("7k/8/8/8/8/2q5/8/B5K1 w - - 0 1"), "a1h8")!!
    assertEquals(sq("c3"), diagonal.front)
    assertEquals(sq("h8"), diagonal.back)
  }

  @Test
  fun rayNeedsAStraightLine() {
    val board = ChessBoard.initial()
    assertNull(rayFor(board, "a1b3"))
    assertNull(rayFor(board, "a1a1"))
    assertNull(rayFor(board, "nonsense"))
    assertNotNull(rayFor(board, "a1h8"))
  }

  @Test
  fun arrowsReadColourAndDash() {
    assertEquals(ArrowSpec(sq("c4"), sq("f7"), Mark.DANGER, false), parseArrow("c4f7:danger"))
    assertEquals(ArrowSpec(sq("c4"), sq("f7"), Mark.KEY, true), parseArrow("c4f7:key:dashed"))
    assertEquals(ArrowSpec(sq("c4"), sq("f7"), Mark.GOOD, true), parseArrow("c4f7:dashed"))
    assertEquals(ArrowSpec(sq("c4"), sq("f7"), Mark.GOOD, false), parseArrow("c4f7"))
    assertNull(parseArrow("c4f7:purple"))
    assertNull(parseArrow("c4"))
    assertNull(parseArrow(""))
  }

  @Test
  fun squaresOutsideTheBoardAreNull() {
    assertEquals(sq("a1"), parseSquare("a1"))
    assertNull(parseSquare("i1"))
    assertNull(parseSquare("a9"))
    assertNull(parseSquare("e"))
    assertNull(parseSquare(null))
  }

  @Test
  fun squaresSayWhatStandsOnThem() {
    val board = ChessBoard.fromFen("4k3/8/8/3q4/4N3/8/8/4K3 w - - 0 1")
    assertEquals("e4, white knight", describeSquare(sq("e4"), board.pieceAt(sq("e4"))))
    assertEquals(
      "d5, black queen, can be taken",
      describeSquare(sq("d5"), board.pieceAt(sq("d5")), canMoveHere = true),
    )
    assertEquals("e3, empty, can move here", describeSquare(sq("e3"), null, canMoveHere = true))
    assertTrue(describePosition(board, mapOf(sq("d5") to Mark.TARGET)).endsWith("Marked as the target: d5."))
  }
}
