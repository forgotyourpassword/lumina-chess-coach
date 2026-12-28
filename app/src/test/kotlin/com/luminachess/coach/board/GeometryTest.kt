package com.luminachess.coach.board

import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.ui.board.bandedSquares
import com.luminachess.coach.ui.board.filesAcross
import com.luminachess.coach.ui.board.railCentre
import com.luminachess.coach.ui.board.railLights
import com.luminachess.coach.ui.board.ranksDown
import com.luminachess.coach.ui.board.squareCenter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private fun sq(name: String) = SquareUtil.fromAlgebraic(name)

private fun marks(color: ShadowColor, vararg names: String) = names.associate { sq(it) to color }

private val dFile = marks(ShadowColor.SAPPHIRE, "d1", "d2", "d3", "d4", "d5", "d6", "d7", "d8")
private val fourthRank = marks(ShadowColor.AMBER, "a4", "b4", "c4", "d4", "e4", "f4", "g4", "h4")

class GeometryTest {

  @Test
  fun everyCoordinateSitsAtTheMiddleOfItsSquare() {
    val length = 400f
    for (flipped in listOf(false, true)) {
      for (square in 0..63) {
        val centre = squareCenter(square, length / 8f, flipped)
        val across = filesAcross(flipped).indexOf(SquareUtil.fileOf(square))
        val down = ranksDown(flipped).indexOf(SquareUtil.rankOf(square))
        assertEquals(centre.x, railCentre(across, length), 0.001f)
        assertEquals(centre.y, railCentre(down, length), 0.001f)
      }
    }
  }

  @Test
  fun coordinatesRunTheOtherWayFromBlacksSide() {
    assertEquals((0..7).toList(), filesAcross(flipped = false))
    assertEquals((7 downTo 0).toList(), ranksDown(flipped = false))
    assertEquals((7 downTo 0).toList(), filesAcross(flipped = true))
    assertEquals((0..7).toList(), ranksDown(flipped = true))
  }

  @Test
  fun aWholeFileLightsOnlyItsLetter() {
    val lights = railLights(dFile)
    assertEquals(mapOf(3 to ShadowColor.SAPPHIRE), lights.files)
    assertTrue(lights.ranks.isEmpty())
  }

  @Test
  fun aWholeRankLightsOnlyItsNumber() {
    val lights = railLights(fourthRank)
    assertTrue(lights.files.isEmpty())
    assertEquals(mapOf(3 to ShadowColor.AMBER), lights.ranks)
  }

  @Test
  fun aCrossingLightsOneLetterAndOneNumberInTheirOwnColours() {
    val lights = railLights(dFile + fourthRank + (sq("d4") to ShadowColor.EMERALD))
    assertEquals(mapOf(3 to ShadowColor.SAPPHIRE), lights.files)
    assertEquals(mapOf(3 to ShadowColor.AMBER), lights.ranks)
  }

  @Test
  fun aSingleSquareLightsBothItsCoordinates() {
    val lights = railLights(marks(ShadowColor.AMBER, "e4"))
    assertEquals(mapOf(4 to ShadowColor.AMBER), lights.files)
    assertEquals(mapOf(3 to ShadowColor.AMBER), lights.ranks)
  }

  @Test
  fun neighboursOfOneColourJoinAndOthersDoNot() {
    assertEquals(dFile.keys, bandedSquares(dFile))
    // Side by side but different colours, or touching only at a corner: each stays on its own.
    assertTrue(bandedSquares(marks(ShadowColor.AMBER, "a1") + marks(ShadowColor.EMERALD, "a2")).isEmpty())
    assertTrue(bandedSquares(marks(ShadowColor.AMBER, "c3", "d4")).isEmpty())
  }

  @Test
  fun aLongDiagonalIsDrawnFlatToo() {
    val diagonal = marks(ShadowColor.EMERALD, "a1", "b2", "c3", "d4", "e5", "f6", "g7", "h8")
    assertEquals(diagonal.keys, bandedSquares(diagonal))
  }
}
