package com.luminachess.coach.lesson

import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.Drill
import com.luminachess.coach.coach.DrillHelp
import com.luminachess.coach.coach.DrillPly
import com.luminachess.coach.coach.DrillSession
import com.luminachess.coach.coach.DrillTone
import com.luminachess.coach.coach.Mark
import com.luminachess.coach.coach.Nudge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DrillSessionTest {

  private fun sq(name: String) = SquareUtil.fromAlgebraic(name)

  private val skewer = Drill(
    id = "d",
    fen = "8/6r1/7p/8/3k4/B7/6PP/6K1 w - - 0 1",
    plies = listOf(
      DrillPly(
        accept = listOf("a3b2"),
        nudge = Nudge(square = "a3", text = "Look."),
        yes = "Check.",
        no = "No.",
        noFor = mapOf("a3f8" to "It can move away."),
        reply = "d4e4",
      ),
      DrillPly(accept = listOf("b2g7"), yes = "Yours.", no = "Take it."),
    ),
  )

  @Test
  fun aWrongMoveLeavesTheBoardAlone() {
    val start = DrillSession.start(skewer)
    val after = start.drag(sq("a3"), sq("c1"))
    assertEquals(start.board.toFen(), after.board.toFen())
    assertEquals("a3c1", after.rejectedMove?.toUci())
    assertEquals("No.", after.message?.text)
    assertEquals(1, after.wrongTries)
  }

  @Test
  fun aNamedWrongMoveGetsItsOwnAnswer() {
    val after = DrillSession.start(skewer).drag(sq("a3"), sq("f8"))
    assertEquals("It can move away.", after.message?.text)
    assertEquals(DrillTone.WRONG, after.message?.tone)
  }

  @Test
  fun theReplyIsPlayedBeforeTheSecondMove() {
    val moved = DrillSession.start(skewer).tap(sq("a3")).tap(sq("b2"))
    assertEquals("a3b2", moved.animatedMove?.toUci())
    assertNotNull(moved.replyPending)
    assertFalse(moved.canMove)

    val replied = moved.applyReply()
    assertEquals("d4e4", replied.animatedMove?.toUci())
    assertEquals(1, replied.plyIndex)
    assertTrue(replied.canMove)
    assertFalse(replied.solved)

    val done = replied.drag(sq("b2"), sq("g7"))
    assertTrue(done.solved)
    assertEquals("Yours.", done.message?.text)
  }

  @Test
  fun helpComesInTwoLevels() {
    val start = DrillSession.start(skewer)
    val nudged = start.askForHelp()
    assertEquals(DrillHelp.NUDGE, nudged.help)
    assertEquals(mapOf("a3" to Mark.PIECE), nudged.helpMarks())
    assertTrue(nudged.helpArrows().isEmpty())

    val shown = nudged.askForHelp()
    assertEquals(mapOf("a3" to Mark.PIECE, "b2" to Mark.GOOD), shown.helpMarks())
    assertEquals(listOf("a3b2:good"), shown.helpArrows())
    assertEquals("a3b2", start.drill.plies[0].accept.single())
  }

  @Test
  fun showMePlaysTheWholeLineAfterThreeWrongTries() {
    var session = DrillSession.start(skewer)
    repeat(2) { session = session.drag(sq("a3"), sq("c1")) }
    assertFalse(session.canShowMe)
    session = session.drag(sq("a3"), sq("c1"))
    assertTrue(session.canShowMe)

    session = session.showMe()
    assertEquals("a3b2", session.lastMove?.toUci())
    session = session.applyReply()
    assertFalse(session.canMove)
    session = session.demonstrate()
    assertEquals("b2g7", session.lastMove?.toUci())
    assertTrue(session.solved)
  }

  @Test
  fun anyMateSolvesAMateDrill() {
    val drill = Drill(
      id = "m",
      fen = "6k1/5ppp/8/8/8/8/8/RR4K1 w - - 0 1",
      mate = true,
      plies = listOf(DrillPly(accept = listOf("a1a8"), no = "Not mate.")),
    )
    assertTrue(DrillSession.start(drill).drag(sq("b1"), sq("b8")).solved)
    assertTrue(DrillSession.start(drill).drag(sq("a1"), sq("a8")).solved)
    assertFalse(DrillSession.start(drill).drag(sq("a1"), sq("a7")).solved)
  }

  @Test
  fun promotionAsksForThePiece() {
    val drill = Drill(
      id = "p",
      fen = "8/3P3k/8/8/8/8/8/6K1 w - - 0 1",
      plies = listOf(DrillPly(accept = listOf("d7d8q"))),
    )
    val asked = DrillSession.start(drill).drag(sq("d7"), sq("d8"))
    assertEquals(sq("d7") to sq("d8"), asked.pendingPromotion)
    assertNull(asked.animatedMove)
    assertFalse(asked.promote(PieceType.KNIGHT).solved)
    assertTrue(asked.promote(PieceType.QUEEN).solved)
    assertNull(asked.cancelPromotion().pendingPromotion)
  }
}
