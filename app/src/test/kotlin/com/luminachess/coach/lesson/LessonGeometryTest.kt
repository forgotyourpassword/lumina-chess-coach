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
    caption = (84 * font).toInt(),
    minText = (112 * font).toInt(),
    bandText = (168 * font).toInt(),
    buttonColumn = 300,
    sidePanel = 340,
    sideGain = 16,
  )

  private fun place(width: Int, height: Int, fold: Fold?, buttons: Int, font: Float = 1f): Pair<LessonArrangement, LessonFrames> {
    val m = metrics(font)
    val arrangement = LessonGeometry.arrangement(width, height, fold, m)
    return arrangement to LessonGeometry.frames(arrangement, width, height, fold, buttons, m)
  }

  private fun assertInside(frames: LessonFrames, width: Int, height: Int) {
    listOf(frames.topBar, frames.visual, frames.text, frames.buttons).forEach {
      assertTrue("$it", it.left >= 0 && it.top >= 0 && it.right <= width && it.bottom <= height)
      assertTrue("$it", it.width > 0 && it.height > 0)
    }
  }

  @Test
  fun coverScreenKeepsTheButtonsAtTheBottomWithLargeText() {
    val (arrangement, frames) = place(360, 800, null, buttons = 170, font = 1.5f)
    assertEquals(LessonArrangement.COVER, arrangement)
    assertInside(frames, 360, 800)
    assertEquals(800 - 12, frames.buttons.bottom)
    assertTrue(frames.text.height >= (112 * 1.5f).toInt())
    assertTrue(frames.visual.bottom <= frames.text.top)
    assertTrue(frames.text.bottom <= frames.buttons.top)
  }

  @Test
  fun innerScreenPutsTheTextBesideTheBoardOnlyWhenThatMakesItLarger() {
    assertEquals(LessonArrangement.STACKED, place(673, 800, null, buttons = 112).first)
    assertEquals(LessonArrangement.SIDE_BY_SIDE, place(1000, 620, null, buttons = 112).first)
  }

  @Test
  fun nothingIsNearTheHingeInTabletop() {
    val fold = Fold(0, 390, 673, 390, horizontal = true)
    val (arrangement, frames) = place(673, 800, fold, buttons = 112)
    assertEquals(LessonArrangement.TABLETOP, arrangement)
    assertInside(frames, 673, 800)
    assertTrue(frames.visual.bottom <= 390 - 12)
    assertTrue(frames.text.top >= 390 + 12)
    assertTrue(frames.buttons.top >= 390 + 12)
  }

  @Test
  fun nothingIsNearTheHingeInBookPosture() {
    val fold = Fold(400, 0, 400, 700, horizontal = false)
    val (arrangement, frames) = place(800, 700, fold, buttons = 112)
    assertEquals(LessonArrangement.BOOK, arrangement)
    assertInside(frames, 800, 700)
    val left = listOf(frames.topBar, frames.visual)
    val right: List<Frame> = listOf(frames.text, frames.buttons)
    assertTrue(left.all { it.right <= 400 - 12 })
    assertTrue(right.all { it.left >= 400 + 12 })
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
