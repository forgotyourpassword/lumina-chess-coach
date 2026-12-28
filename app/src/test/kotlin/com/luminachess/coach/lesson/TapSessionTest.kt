package com.luminachess.coach.lesson

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.BoardSide
import com.luminachess.coach.coach.TapAnswer
import com.luminachess.coach.coach.TapSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TapSessionTest {

  private fun sq(name: String) = SquareUtil.fromAlgebraic(name)
  private fun squares(vararg names: String) = names.map(::sq).toSet()

  @Test
  fun reachIsEverySquareThePieceCanMoveTo() {
    val board = ChessBoard.fromFen("7k/8/8/8/3N4/8/8/6K1 b - - 0 1")
    val targets = TapSession.targets(board, TapAnswer(reach = "d4"))
    assertEquals(squares("c6", "e6", "f5", "f3", "e2", "c2", "b3", "b5"), targets)
  }

  @Test
  fun reachWorksForThePieceOfTheSideNotToMove() {
    // White to move, asked about the black knight on a5: it can go to b7, b3 and c4 (c6 holds its own pawn).
    val board = ChessBoard.fromFen("4k3/8/2p5/n7/2B5/8/8/4K3 w - - 0 1")
    val answer = TapAnswer(reach = "a5")
    assertEquals(squares("b7", "b3", "c4"), TapSession.targets(board, answer))
    var session = TapSession.start(board, answer, need = 3)
    listOf("b7", "b3", "c4").forEach { session = session.tap(sq(it)) }
    assertTrue(session.solved)
  }

  @Test
  fun loosePiecesAreAttackedAndUndefended() {
    // The knight on c5 is attacked by the queen and has no defender. The pawn on d2 is attacked but guarded.
    val board = ChessBoard.fromFen("6k1/8/8/q1N5/8/8/3P4/4K3 w - - 0 1")
    val targets = TapSession.targets(board, TapAnswer(loose = BoardSide.WHITE))
    assertEquals(squares("c5"), targets)
  }

  @Test
  fun squaresAreFoundOneByOne() {
    val board = ChessBoard.initial()
    var session = TapSession.start(board, TapAnswer(squares = listOf("e4", "d4", "e5")), need = 2)
    session = session.tap(sq("a1"))
    assertEquals(sq("a1"), session.wrong)
    session = session.tap(sq("e4"))
    assertNull(session.wrong)
    session = session.tap(sq("e4"))
    assertEquals(1, session.found.size)
    assertFalse(session.solved)
    assertEquals(2, session.need)
    session = session.tap(sq("d4"))
    assertTrue(session.solved)
    assertEquals(session, session.tap(sq("a1")))
  }
}
