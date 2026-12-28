package com.luminachess.coach.ui.board

import androidx.compose.ui.geometry.Offset
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.ShadowColor

/** Board square shown in screen column [col] and row [row] (0,0 is top left). */
internal fun screenPosToSquare(col: Int, row: Int, flipped: Boolean): Int {
  val file = if (flipped) 7 - col else col
  val rank = if (flipped) row else 7 - row
  return SquareUtil.of(file, rank)
}

/** Screen column and row of [sq]. */
internal fun squareToScreenPos(sq: Int, flipped: Boolean): Pair<Int, Int> {
  val file = SquareUtil.fileOf(sq)
  val rank = SquareUtil.rankOf(sq)
  val col = if (flipped) 7 - file else file
  val row = if (flipped) rank else 7 - rank
  return col to row
}

/** Square under a touch at [offset], or null outside the board. */
internal fun offsetToSquare(offset: Offset, sqSize: Float, flipped: Boolean): Int? {
  if (offset.x < 0f || offset.y < 0f) return null
  val col = (offset.x / sqSize).toInt()
  val row = (offset.y / sqSize).toInt()
  if (col !in 0..7 || row !in 0..7) return null
  return screenPosToSquare(col, row, flipped)
}

internal fun squareTopLeft(sq: Int, sqSize: Float, flipped: Boolean): Offset {
  val (col, row) = squareToScreenPos(sq, flipped)
  return Offset(col * sqSize, row * sqSize)
}

internal fun squareCenter(sq: Int, sqSize: Float, flipped: Boolean): Offset {
  val (col, row) = squareToScreenPos(sq, flipped)
  return Offset(col * sqSize + sqSize / 2f, row * sqSize + sqSize / 2f)
}

/** File indices from left to right. */
internal fun filesAcross(flipped: Boolean): List<Int> = List(8) { SquareUtil.fileOf(screenPosToSquare(it, 0, flipped)) }

/** Rank indices from top to bottom. */
internal fun ranksDown(flipped: Boolean): List<Int> = List(8) { SquareUtil.rankOf(screenPosToSquare(0, it, flipped)) }

/** The centre of the [index]th of eight equal steps along a rail [length] pixels long. */
internal fun railCentre(index: Int, length: Float): Float = (index + 0.5f) * length / 8f

/** The letters and numbers to light, by file and rank index. */
internal data class RailLights(val files: Map<Int, ShadowColor>, val ranks: Map<Int, ShadowColor>)

/**
 * Which coordinates to light for [marks]. A whole marked file lights its letter only, and a whole rank its
 * number only, so the one being taught is not lost among the eight it runs across. Other marked squares light
 * both their letter and their number.
 */
internal fun railLights(marks: Map<Int, ShadowColor>): RailLights {
  val fullFiles = (0..7).filter { file -> (0..7).all { SquareUtil.of(file, it) in marks } }
  val fullRanks = (0..7).filter { rank -> (0..7).all { SquareUtil.of(it, rank) in marks } }
  val loose = marks.filterKeys { SquareUtil.fileOf(it) !in fullFiles && SquareUtil.rankOf(it) !in fullRanks }

  fun commonest(squares: List<Int>): ShadowColor =
    squares.mapNotNull { marks[it] }.groupingBy { it }.eachCount().maxBy { it.value }.key

  val files = loose.entries.associate { SquareUtil.fileOf(it.key) to it.value }.toMutableMap()
  val ranks = loose.entries.associate { SquareUtil.rankOf(it.key) to it.value }.toMutableMap()
  for (file in fullFiles) files[file] = commonest((0..7).map { SquareUtil.of(file, it) })
  for (rank in fullRanks) ranks[rank] = commonest((0..7).map { SquareUtil.of(it, rank) })
  return RailLights(files, ranks)
}

/** True when the squares next to each other on one side share [square]'s colour. */
internal fun sameMark(marks: Map<Int, ShadowColor>, square: Int, fileStep: Int, rankStep: Int): Boolean {
  val file = SquareUtil.fileOf(square) + fileStep
  val rank = SquareUtil.rankOf(square) + rankStep
  return SquareUtil.isValid(file, rank) && marks[SquareUtil.of(file, rank)] == marks[square]
}

/** How many squares of one colour it takes before even the separate ones are drawn flat. */
private const val MANY_MARKS = 5

/**
 * The marked squares to draw as flat bands: those that touch another of the same colour along a side, and all
 * of a colour that covers many squares (a diagonal, say). The rest keep the glowing single-square look.
 */
internal fun bandedSquares(marks: Map<Int, ShadowColor>): Set<Int> {
  val counts = marks.values.groupingBy { it }.eachCount()
  return marks.filter { (square, color) ->
    counts.getValue(color) >= MANY_MARKS ||
      sameMark(marks, square, 1, 0) || sameMark(marks, square, -1, 0) ||
      sameMark(marks, square, 0, 1) || sameMark(marks, square, 0, -1)
  }.keys
}
