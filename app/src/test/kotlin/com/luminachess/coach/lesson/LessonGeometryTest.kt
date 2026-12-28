package com.luminachess.coach.lesson

import com.luminachess.coach.coach.ScaleMath
import com.luminachess.coach.ui.lesson.Fold
import com.luminachess.coach.ui.lesson.Frame
import com.luminachess.coach.ui.lesson.LessonArrangement
import com.luminachess.coach.ui.lesson.LessonFrames
import com.luminachess.coach.ui.lesson.LessonGeometry
import com.luminachess.coach.ui.lesson.LessonMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Sizes are in dp here, as if the density were 1. */
class LessonGeometryTest {

  private fun metrics(font: Float = 1f) = LessonMetrics(
    wideFrom = 600,
    topBar = 44,
    margin = 12,
    hingeGap = 12,
    caption = (120 * font).toInt(),
    minBoard = 200,
    minText = (112 * font).toInt(),
    bandText = (168 * font).toInt(),
    buttonColumn = 300,
    sidePanel = 340,
    sideGain = 16,
    shortBelow = 480,
    minPanel = (120 * font).toInt(),
    smallBoard = 140,
  )

  private class Placed(val arrangement: LessonArrangement, val frames: LessonFrames)

  /** Lays a screen out the way the layout does, with a panel and a square board that ask for these sizes. */
  private fun place(
    width: Int,
    height: Int,
    fold: Fold?,
    buttons: Int,
    font: Float = 1f,
    panel: Int = 120,
  ): Placed {
    val m = metrics(font)
    val arrangement = LessonGeometry.arrangement(width, height, fold, m)
    val panelRoom = LessonGeometry.panelRoom(arrangement, width, height, fold, buttons, m)
    val panelHeight = minOf(panel, panelRoom.maxHeight)
    val room = LessonGeometry.visualRoom(arrangement, width, height, fold, buttons, panelHeight, m)
    val board = minOf(room.width, room.maxHeight).coerceAtLeast(room.minHeight)
    return Placed(
      arrangement,
      LessonGeometry.frames(arrangement, width, height, fold, buttons, panelHeight, board, m),
    )
  }

  private fun assertInside(frames: LessonFrames, width: Int, height: Int, stacked: Boolean = true) {
    listOf(frames.topBar, frames.visual, frames.panel, frames.text, frames.buttons).forEach {
      assertTrue("$it", it.left >= 0 && it.top >= 0 && it.right <= width && it.bottom <= height)
      assertTrue("$it", it.width > 0 && it.height > 0)
    }
    if (stacked) assertTrue(frames.visual.bottom <= frames.panel.top)
  }

  @Test
  fun theCoverScreenGivesTheBoardItsFullWidth() {
    val placed = place(411, 860, null, buttons = 76, panel = 140)
    assertEquals(LessonArrangement.COVER, placed.arrangement)
    assertInside(placed.frames, 411, 860)
    assertEquals(411, placed.frames.visual.height)
    assertEquals(placed.frames.visual.bottom, placed.frames.panel.top)
    assertEquals(placed.frames.panel.bottom, placed.frames.text.top)
  }

  @Test
  fun coverScreenKeepsTheButtonsAtTheBottomWithLargeText() {
    val placed = place(360, 800, null, buttons = 170, font = 1.5f, panel = 400)
    val frames = placed.frames
    assertInside(frames, 360, 800)
    assertEquals(800 - 12, frames.buttons.bottom)
    // The panel gives way before the board gets small or the text loses its room.
    assertTrue(frames.visual.height >= 200)
    assertTrue(frames.text.height >= (112 * 1.5f).toInt())
    assertTrue(frames.text.bottom <= frames.buttons.top)
  }

  @Test
  fun innerScreenPutsTheTextBesideTheBoardOnlyWhenThatMakesItLarger() {
    val stacked = place(840, 840, null, buttons = 76)
    assertEquals(LessonArrangement.STACKED, stacked.arrangement)
    assertInside(stacked.frames, 840, 840)
    val side = place(1000, 620, null, buttons = 76)
    assertEquals(LessonArrangement.SIDE_BY_SIDE, side.arrangement)
    assertInside(side.frames, 1000, 620)
    assertTrue(side.frames.panel.right <= side.frames.text.left)
  }

  @Test
  fun aLowWideWindowPutsTheBoardBesideTheCaptionAndControls() {
    val placed = place(568, 300, null, buttons = 64, panel = 140)
    val frames = placed.frames
    assertEquals(LessonArrangement.SHORT, placed.arrangement)
    assertInside(frames, 568, 300, stacked = false)
    assertTrue("panel ${frames.panel}", frames.panel.height >= 120)
    assertTrue("board ${frames.visual}", frames.visual.height >= 200)
    assertTrue(frames.visual.right <= frames.panel.left)
    assertTrue(frames.panel.bottom <= frames.text.top)
    assertTrue(frames.text.bottom <= frames.buttons.top)
    // The cover screen on its side is the same case.
    assertEquals(LessonArrangement.SHORT, place(900, 411, null, buttons = 64).arrangement)
  }

  @Test
  fun aSmallWindowStillHasRoomForTheCaptionAndControls() {
    // Half of a split screen, upright: too little for everything, so the panel is served first.
    val half = place(411, 420, null, buttons = 64, panel = 140)
    assertEquals(LessonArrangement.COVER, half.arrangement)
    assertInside(half.frames, 411, 420)
    assertTrue("panel ${half.frames.panel}", half.frames.panel.height >= 120)
    assertTrue("board ${half.frames.visual}", half.frames.visual.height >= 140)
    // Drill buttons and large text in a low window: the panel is small, and scrolls, but it is there.
    val large = place(568, 300, null, buttons = 130, font = 1.5f, panel = 200)
    assertTrue("panel ${large.frames.panel}", large.frames.panel.height >= 100)
    assertTrue(large.frames.buttons.bottom <= 300)
  }

  @Test
  fun inTabletopOnlyTheTopBarAndTheBoardAreAboveTheHinge() {
    val fold = Fold(0, 420, 840, 420, horizontal = true)
    val placed = place(840, 840, fold, buttons = 76, panel = 190)
    val frames = placed.frames
    assertEquals(LessonArrangement.TABLETOP, placed.arrangement)
    assertInside(frames, 840, 840)
    assertEquals(420 - 12 - 44, frames.visual.height)
    assertTrue(frames.topBar.bottom <= frames.visual.top)
    listOf(frames.panel, frames.text, frames.buttons).forEach { assertTrue("$it", it.top >= 420 + 12) }
    assertTrue(frames.panel.bottom <= frames.buttons.top)
  }

  @Test
  fun nothingIsNearTheHingeInBookPosture() {
    val fold = Fold(420, 0, 420, 800, horizontal = false)
    val placed = place(840, 800, fold, buttons = 76)
    val frames = placed.frames
    assertEquals(LessonArrangement.BOOK, placed.arrangement)
    assertInside(frames, 840, 800)
    val left: List<Frame> = listOf(frames.topBar, frames.visual, frames.panel)
    val right: List<Frame> = listOf(frames.text, frames.buttons)
    assertTrue(left.all { it.right <= 420 - 12 })
    assertTrue(right.all { it.left >= 420 + 12 })
  }

  @Test
  fun theBalanceCountsOnlyThePiecesThatHaveLanded() {
    val queen = listOf(ScaleMath.piece("Q")!!, ScaleMath.piece("P")!!)
    assertEquals(0, ScaleMath.landedPoints(queen, listOf(0f, 0.9f)))
    assertEquals(9, ScaleMath.landedPoints(queen, listOf(1f, 0.9f)))
    // Asking again, as after the effect restarts, gives the same total and not twice it.
    assertEquals(10, ScaleMath.landedPoints(queen, listOf(1f, 1f)))
    assertEquals(10, ScaleMath.landedPoints(queen, listOf(1f, 1f)))
  }

  @Test
  fun theBalanceTipsTowardsTheHeavierSide() {
    assertEquals(0f, ScaleMath.tilt(3, ScaleMath.points(listOf("p", "p", "p"))), 0f)
    assertTrue(ScaleMath.tilt(9, 3) < 0f)
    assertTrue(ScaleMath.tilt(3, 5) > 0f)
    assertEquals(ScaleMath.MAX_TILT, ScaleMath.tilt(0, 30), 0f)
    assertEquals(listOf(true to 0, false to 0, false to 1), ScaleMath.dropOrder(1, 2))
    assertEquals("1 queen and 2 pawns", ScaleMath.describe(listOf("Q", "P", "P")))
  }
}
