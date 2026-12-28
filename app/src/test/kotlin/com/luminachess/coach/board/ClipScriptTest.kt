package com.luminachess.coach.board

import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.Beat
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.coach.Grade
import com.luminachess.coach.coach.LessonJson
import com.luminachess.coach.coach.Mark
import com.luminachess.coach.ui.board.BUMP_MILLIS
import com.luminachess.coach.ui.board.BeatTiming
import com.luminachess.coach.ui.board.ClipTimeline
import com.luminachess.coach.ui.board.FADE_OUT_MILLIS
import com.luminachess.coach.ui.board.Playback
import com.luminachess.coach.ui.board.SLIDE_MILLIS
import com.luminachess.coach.ui.board.StampKind
import com.luminachess.coach.ui.board.TagRequest
import com.luminachess.coach.ui.board.describeFrame
import com.luminachess.coach.ui.board.holdMillis
import com.luminachess.coach.ui.board.pieceBox
import com.luminachess.coach.ui.board.placeTags
import com.luminachess.coach.ui.board.scriptFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun sq(name: String) = SquareUtil.fromAlgebraic(name)

private val skewer = """
  {
    "fen": "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1",
    "view": "white",
    "beats": [
      { "say": "The king stands in front of the rook.", "marks": {"e8": "key", "h8": "target"} },
      { "say": "The rook checks along the rank.", "move": "a1a8", "ray": "a8h8", "claims": ["check", "skewer:a8:e8:h8"] },
      { "say": "The king has to step off the rank.", "move": "e8d7", "grade": "reply" },
      { "say": "Now the rook behind it is free.", "move": "a8h8", "claims": ["wins:5"] }
    ]
  }
"""

class ClipScriptTest {

  private fun skewerScript() = scriptFor(LessonJson.decodeFromString<Clip>(skewer))

  @Test
  fun theExampleClipPlaysThrough() {
    val frames = skewerScript().frames
    assertEquals(4, frames.size)
    assertTrue(frames.drop(1).all { it.move != null })
    assertEquals(mapOf(sq("e8") to Mark.KEY, sq("h8") to Mark.TARGET), frames[0].marks)
    assertEquals(sq("e8"), frames[1].ray!!.front)
    assertEquals(sq("h8"), frames[1].ray!!.back)
    assertEquals(Grade.REPLY, frames[2].beat.grade)
    assertEquals(listOf(StampKind.CHECK), frames[1].stamps.map { it.kind })
    assertEquals("+5 points", frames[3].stamps.single { it.kind == StampKind.WINS }.text)
    assertEquals(frames[2].board.toFen(), frames[3].before.toFen())
    assertTrue(describeFrame(frames[1]).contains("A line runs from a8 to h8."))
  }

  @Test
  fun overlaysArriveAfterTheMoveLands() {
    val frames = skewerScript().frames
    assertEquals(SLIDE_MILLIS, frames[1].revealStartMillis)
    assertTrue(frames[1].actionMillis > SLIDE_MILLIS)
    assertEquals(0, frames[0].revealStartMillis)
  }

  @Test
  fun aBumpHasItsOwnTime() {
    val script = scriptFor(
      Clip("4k3/4n3/8/8/8/8/8/4R1K1 b - - 0 1", beats = listOf(Beat("It cannot move.", bump = "e7c6"))),
    )
    val frame = script.frames.single()
    assertEquals(sq("e7"), frame.bump!!.from)
    assertEquals(BUMP_MILLIS, frame.actionMillis)
  }

  @Test
  fun mistakesAreStamped() {
    val script = scriptFor(
      Clip("4k3/8/5p2/8/8/8/1B6/4K3 w - - 0 1", beats = listOf(Beat("Too close.", move = "b2e5", grade = Grade.MISTAKE))),
    )
    assertEquals(listOf(StampKind.MISTAKE), script.frames.single().stamps.map { it.kind })
  }

  @Test
  fun mateAndStalemateAreReadFromThePosition() {
    fun stamps(fen: String) = scriptFor(Clip(fen, beats = listOf(Beat("Look.")))).frames.single().stamps.map { it.kind }
    assertEquals(listOf(StampKind.MATE), stamps("3R2k1/5ppp/8/8/8/8/8/6K1 b - - 0 1"))
    assertEquals(listOf(StampKind.STALEMATE), stamps("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1"))
  }

  @Test
  fun badInputIsLeftOutAndNothingThrows() {
    val nonsense = Beat(
      say = "Nonsense.",
      move = "zz99",
      bump = "q",
      marks = mapOf("k9" to Mark.KEY),
      labels = mapOf("x" to "y", "a1" to " "),
      arrows = listOf("nonsense", "a1a2:purple"),
      reach = "z9",
      tally = "",
      escape = true,
      ray = "a1b3",
      lock = listOf("?"),
      claims = listOf("wins:x", "tally"),
    )
    for (fen in listOf("garbage", "", "8/8/8/8/8/8/8/8 w - - 0 1", "4k3/8/8/8/8/8/8/4K3 w - z9 0 1")) {
      val frame = scriptFor(Clip(fen, beats = listOf(nonsense))).frames.single()
      assertNull(frame.move)
      assertNull(frame.bump)
      assertNull(frame.reach)
      assertNull(frame.tally)
      assertNull(frame.ray)
      assertTrue(frame.marks.isEmpty() && frame.labels.isEmpty() && frame.arrows.isEmpty() && frame.locks.isEmpty())
      assertNotNull(describeFrame(frame))
    }
  }

  @Test
  fun aBadMoveDoesNotStopTheBeatsAfterIt() {
    val script = scriptFor(
      Clip(
        "4k3/8/8/8/8/8/8/R3K3 w - - 0 1",
        beats = listOf(Beat("Illegal.", move = "a1b2"), Beat("Legal.", move = "a1a7")),
      ),
    )
    assertNull(script.frames[0].move)
    assertNotNull(script.frames[1].move)
  }

  @Test
  fun aClipWithNoBeatsShowsItsPosition() {
    assertEquals(1, scriptFor(Clip("4k3/8/8/8/8/8/8/4K3 w - - 0 1", beats = emptyList())).frames.size)
  }

  @Test
  fun holdGrowsWithWordsAndTheLastBeatLingers() {
    assertEquals(1200 + 3 * 250, holdMillis("Take the rook.", last = false))
    assertEquals(1200 + 3 * 250 + 1500, holdMillis("Take the rook.", last = true))
  }

  private val timeline = ClipTimeline(listOf(BeatTiming(400, 1000), BeatTiming(600, 2000)))

  @Test
  fun timelineFindsTheBeatAndFadesAtTheEnd() {
    assertEquals(0, timeline.beatAt(0))
    assertEquals(1, timeline.beatAt(1400))
    assertEquals(1, timeline.beatAt(timeline.loopMillis - 1))
    assertEquals(4000L + FADE_OUT_MILLIS, timeline.loopMillis)
    assertEquals(1f, timeline.fadeAt(0, loops = 0), 0.001f)
    assertEquals(0f, timeline.fadeAt(0, loops = 1), 0.001f)
    assertEquals(0f, timeline.fadeAt(timeline.loopMillis, loops = 0), 0.001f)
  }

  @Test
  fun playingCountsEachLoopOnceAndStartsAgain() {
    var state = Playback()
    var finishes = 0
    repeat(1000) {
      val next = state.advance(16, timeline)
      if (next.finished > state.finished) finishes++
      state = next
    }
    // 16 seconds of a loop 4.3 seconds long, whose hold ends at 4, 8.3 and 12.6 seconds.
    assertEquals(3, finishes)
    assertEquals(3, state.loops)
  }

  @Test
  fun aDotPlaysThatBeatOnceAndStops() {
    var state = Playback().jumpTo(1, timeline)
    assertTrue(state.paused && state.running)
    assertEquals(1400L, state.elapsed)
    repeat(100) { state = state.advance(16, timeline) }
    assertEquals(2000L, state.elapsed)
    assertTrue(!state.running)
    assertEquals(state, state.advance(16, timeline))
    assertTrue(state.play().running)
  }

  @Test
  fun pausingFreezesTime() {
    val state = Playback().advance(100, timeline).pause()
    assertEquals(state, state.advance(500, timeline))
  }

  @Test
  fun tagsStayOnTheBoardAndOffTheirOwnPiece() {
    val board = 360f
    val all = (0..63).toSet()
    for (flipped in listOf(false, true)) {
      for (square in 0..63) {
        for (occupied in listOf(all, setOf(square), emptySet())) {
          val tag = placeTags(listOf(TagRequest(square, 80f, 22f)), board, occupied, flipped).single().rect
          assertTrue("on board $square", tag.left >= 0f && tag.top >= 0f && tag.right <= board && tag.bottom <= board)
          if (square in occupied) {
            assertTrue("off piece $square", !tag.overlaps(pieceBox(square, board / 8f, flipped)))
          }
        }
      }
    }
  }

  @Test
  fun tagsDoNotSitOnEachOther() {
    val places = placeTags(
      listOf(TagRequest(sq("d4"), 90f, 22f), TagRequest(sq("e4"), 90f, 22f), TagRequest(sq("f4"), 90f, 22f)),
      boardSize = 360f,
      occupied = setOf(sq("d4"), sq("e4"), sq("f4")),
      flipped = false,
    )
    for (i in places.indices) {
      for (j in i + 1 until places.size) assertTrue(!places[i].rect.overlaps(places[j].rect))
    }
  }
}
